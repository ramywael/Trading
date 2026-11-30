package com.trading.userservice.service;

import com.trading.common.exception.BusinessException;
import com.trading.userservice.dto.AuthResponse;
import com.trading.userservice.dto.LoginRequest;
import com.trading.userservice.dto.RegisterRequest;
import com.trading.userservice.dto.UserResponse;
import com.trading.userservice.entity.User;
import com.trading.userservice.exception.UserErrorCode;
import com.trading.userservice.repository.UserRepository;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.math.BigDecimal;
import java.sql.Date;
import java.time.Duration;
import java.time.Instant;
import java.util.*;

@Service
@Slf4j
@RequiredArgsConstructor
public class UserService {


    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final KafkaTemplate<String, Object> kafkaTemplate;

    @Value("${jwt.refresh-expiration}")
    private Duration refreshExpiration;

    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.access-expiration}")
    private Duration accessExpiration;

    private static final String USER_REGISTERATION_TOPIC = "user.registered";


    private final StringRedisTemplate redisTemplate; //It Doens't Require Config File And It Converts Java Values into bytes and open and close the connection for it self

    // it answers the question if this refersh token is still valid or not?
    private static final String REFRESH_KEY = "refresh:"; // The Key Will Be refresh:<JTI Value> and the value will be the user-id

    //it searches for all the refresh token for specific user

    /**
     * KEY                     VALUE
     * user:refresh:user-1(User-id)     {abc-123, def-456, ghi-789}(JTI)
     */
    private static final String USER_REFRESH_KEY = "user:refresh:"; //


    public AuthResponse register(RegisterRequest registerRequest) {
        log.info("registering user :{}", registerRequest.getEmail());

        //Check If User Exists or not
        if (userRepository.existsByEmail(registerRequest.getEmail())) {
            throw new BusinessException(UserErrorCode.EMAIL_ALREADY_EXISTS, registerRequest.getEmail());
        }

        User user = new User();
        user.setFirstName(registerRequest.getFirstName());
        user.setLastName(registerRequest.getLastName());
        user.setEmail(registerRequest.getEmail());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setWalletBalance(
                registerRequest.getInitialDeposit() != null
                        ? registerRequest.getInitialDeposit()
                        : BigDecimal.valueOf(10000)
        );
        User savedUser = userRepository.save(user);

        log.info("User Registered {}", savedUser.getId());


        //Publish user Registered To Kafka

        Map<String, Object> userRegisteredEvent = new HashMap<>();
        userRegisteredEvent.put("userId", savedUser.getId());
        userRegisteredEvent.put("firstName", savedUser.getFirstName());
        userRegisteredEvent.put("lastName", savedUser.getLastName());
        userRegisteredEvent.put("email", savedUser.getEmail());
        userRegisteredEvent.put("walletBalance", savedUser.getWalletBalance());


        // Notify Kafka
        kafkaTemplate.send(USER_REGISTERATION_TOPIC, savedUser.getId(), userRegisteredEvent);


        String token = generateAccessToken(savedUser.getId(), savedUser.getEmail());


        String refreshToken = generateRefreshToken(savedUser.getId());


        return buildAuthResponse(savedUser, token, refreshToken);

    }


    /*
     * Swap a refresh token for a new access token + a new refresh token (rotation).
     * Public: the controller calls it from POST /api/v1/users/refresh.
     * Every failure is a 401, so the client knows to send the user back to login.
     */
    public AuthResponse refreshToken(String token) {

        // 1. Verify signature + expiry. Only the parsing is in try/catch,
        //    so the checks below keep their own messages.
        Claims claims;
        try {
            claims = parseToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            
            throw new BusinessException(UserErrorCode.INVALID_REFRESH_TOKEN);
        }

        // 2. Only refresh tokens are accepted here (the gateway accepts only access tokens)
        if (!Objects.equals(claims.get("type", String.class), "refresh")) {
            throw new BusinessException(UserErrorCode.INVALID_REFRESH_TOKEN);
        }


        // ⬇ NEW — 3. Consume the token: it may be used only once
        String jti = claims.getId();
        String userId = claims.getSubject();


        Boolean deleted = redisTemplate.delete(REFRESH_KEY + jti);

        if (!Boolean.TRUE.equals(deleted)) {
            // Signature and exp are valid, but the jti is gone:
            // this token was already used (or logged out / revoked) → someone may have a copy
            log.warn("Refresh token reuse detected for user {}", userId);
            revokeAll(userId);
            throw new BusinessException(UserErrorCode.REFRESH_TOKEN_REUSED);
        }

        // Used up: also take it out of the user's list
        redisTemplate.opsForSet().remove(USER_REFRESH_KEY + userId, jti);

        // 3. The refresh token has no email, so load the user (also blocks deleted users)
        User user = userRepository.findById(claims.getSubject())
                .orElseThrow(() -> new BusinessException(UserErrorCode.INVALID_REFRESH_TOKEN)); // deleted user: back to login

        // 4. New pair of tokens
        String accessToken = generateAccessToken(user.getId(), user.getEmail());
        String refreshToken = generateRefreshToken(user.getId());
        return buildAuthResponse(user, accessToken, refreshToken);
    }


    /*
     * Deletes ALL refresh tokens of a user → every device must log in again.
     * Used when a refresh token is reused (possible theft).
     */
    private void revokeAll(String userId) {
        // 1. Which tokens does this user have?   SMEMBERS user:refresh:<userId>
        Set<String> jtis = redisTemplate.opsForSet().members(USER_REFRESH_KEY + userId);

        // Delete Every refresh:<jti> key in One Call Del  refresh:a refresh:b refresh:c

        if (jtis != null && !jtis.isEmpty()) {
            List<String> keys = jtis.stream()
                    .map(jti -> REFRESH_KEY + jti) // add the prefix to rach one
                    .toList();
            redisTemplate.delete(keys);
        }
        redisTemplate.delete(USER_REFRESH_KEY + userId);

        log.warn("All refresh tokens revoked for user {}", userId);
    }


    ///
    /// Build the signing key from the secret
    ///
    /// Decode the Base64 secret into bytes, then turn the bytes into an HMAC key:
    ///
    /// @return
    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtSecret));
    }


    private Claims parseToken(String token) {
        return Jwts.parser()
                .verifyWith(signingKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }


    /*
     * Logs out ONE device: deletes this refresh token's jti, so it can't be used again.
     * Never fails: an invalid or already-dead token is simply ignored.
     */

    public void logOut(String token) {
        // 1. Read the token. If it's invalid or expired, there is nothing to revoke
        Claims claims;
        try {
            claims = parseToken(token);
        } catch (JwtException | IllegalArgumentException e) {
            return;
        }

        // 2. Only refresh tokens have a jti in Redis
        if (!Objects.equals(claims.get("type", String.class), "refresh")) {
            return;
        }

        String jti = claims.getId();
        String userId = claims.getSubject();


        // 3. Delete "this token is allowed"   DEL refresh:<jti>
        redisTemplate.delete(REFRESH_KEY + jti);

        // 4. Remove it from the user's list   SREM user:refresh:<userId> <jti>
        redisTemplate.opsForSet().remove(USER_REFRESH_KEY + userId, jti);


        log.info("User {} logged out (jti {})", userId, jti);

    }

    private String generateAccessToken(String userId, String email) {

        Instant now = Instant.now();
        Instant exp = now.plus(accessExpiration);


        return Jwts.builder()
                .subject(userId)
                .claim("email", email)
                .claim("type", "access")
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey())
                .compact();

    }


    private String generateRefreshToken(String userId) {

        // Unique id for this token; it will be the Redis key that marks it as still valid
        String jti = UUID.randomUUID().toString();

        Instant now = Instant.now();
        Instant exp = now.plus(refreshExpiration);

        String token = Jwts.builder()
                .id(jti)                 // the "jti" claim; read back with claims.getId()
                .subject(userId)
                .claim("type", "refresh")
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(signingKey())
                .compact();

        // 2. "This token is allowed": refresh:<jti> → userId, deleted by Redis after 7 days
        redisTemplate.opsForValue().set(REFRESH_KEY + jti, userId, refreshExpiration);
        // 3. Add this jti to the user's list of tokens
        redisTemplate.opsForSet().add(USER_REFRESH_KEY + userId, jti);

        // 4. Give that list the same lifetime, so it doesn't stay in Redis forever
        redisTemplate.expire(USER_REFRESH_KEY + userId, refreshExpiration);

        // 5. Now return it
        return token;

    }




    /*
        add Funds To Wallet
     *
     *
     *
     *
     *
     */

    public UserResponse addFunds(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND, userId));

        user.setWalletBalance(user.getWalletBalance().add(amount));

        User savedUser = userRepository.save(user);


        log.info("Funds Added : {} To User : {}", amount, userId);
        return mapToResponse(savedUser);

    }


    /*
        Credit funds to wallet - Called on Sell Order
      *
      *
      *
      *
      *
      *
      *
     */


    public UserResponse creditFunds(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND, userId));

        user.setWalletBalance(user.getWalletBalance().add(amount));

        User savedUser = userRepository.save(user);


        log.info("Funds credited : {} To User : {}", amount, userId);
        return mapToResponse(savedUser);

    }


    /*
        Deduct finds from wallet - Called on Buy Order
      *
      *
      *
      *
      *
      *
     */


    public UserResponse deductMoney(String userId, BigDecimal amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND, userId));


        if (user.getWalletBalance().compareTo(amount) < 0) {
            throw new BusinessException(UserErrorCode.INSUFFICIENT_BALANCE, amount, user.getWalletBalance());
        }


        user.setWalletBalance(user.getWalletBalance().subtract(amount));

        User savedUser = userRepository.save(user);


        log.info("Funds deducted : {} To User : {}", amount, userId);
        return mapToResponse(savedUser);
    }


    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        AuthResponse response = new AuthResponse();
        response.setUserId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setWalletBalance(user.getWalletBalance());
        response.setAccessToken(accessToken);
        response.setRefreshToken(refreshToken);
        return response;
    }


    public AuthResponse login(LoginRequest loginRequest) {
        log.info("login attempt : {}", loginRequest.getEmail());

        User user = userRepository.findByEmail(loginRequest.getEmail()).orElseThrow(
                () -> new BusinessException(UserErrorCode.INVALID_CREDENTIALS)); // same as wrong password: don't reveal which emails exist


        if (!passwordEncoder.matches(loginRequest.getPassword(), user.getPassword())) {
            throw new BusinessException(UserErrorCode.INVALID_CREDENTIALS);
        }

        log.info("login successfully : {}", user.getId());


        String token = generateAccessToken(user.getId(), user.getEmail());


        String refreshToken = generateRefreshToken(user.getId());


        return buildAuthResponse(user, token, refreshToken);


    }


    /*
     * Get User By Id
     * Called By Other Services via feign (internal)
     *
     *
     */

    public UserResponse getUserById(String userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new BusinessException(UserErrorCode.USER_NOT_FOUND, userId));

        return mapToResponse(user);

    }


    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setWalletBalance(user.getWalletBalance());
        response.setUserStatus(user.getUserStatus());

        return response;

    }

}
