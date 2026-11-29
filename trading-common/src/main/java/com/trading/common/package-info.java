/**
 * Shared infrastructure for the Trading Lab services: error format, exceptions and handlers.
 * <p>
 * Outside every service's package on purpose: services don't component-scan it,
 * it is loaded through Spring Boot auto-configuration instead.
 */
package com.trading.common;
