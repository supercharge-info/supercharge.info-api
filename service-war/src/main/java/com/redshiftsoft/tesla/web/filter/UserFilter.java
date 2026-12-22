package com.redshiftsoft.tesla.web.filter;


import com.google.common.cache.LoadingCache;
import com.redshiftsoft.tesla.dao.user.User;
import com.redshiftsoft.tesla.web.mvc.userlogin.LoginCookie;
import org.springframework.stereotype.Component;

import jakarta.annotation.Resource;
import jakarta.servlet.*;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * This filter puts a 'User' object in thread scope based on the user login cookie in each request.
 */
@Component
public class UserFilter implements Filter {

    private static final Logger LOG = Logger.getLogger(UserFilter.class.getName());

    @Resource(name = "userFilterCache")
    private LoadingCache<String, User> cache;

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain filterChain) throws IOException, ServletException {

        try {
            Cookie cookie = CookieHelper.getCookie((HttpServletRequest) req, LoginCookie.NAME);
            // get user id
            if (cookie != null) {
                try {
                    String cookieValue = cookie.getValue();
                    User user = cache.get(cookieValue);
                    Security.setAuth(user);
                } catch (Throwable e) {
                    LOG.warning("cache loader threw exception: " + e.getMessage());
                    CookieHelper.removeCookie((HttpServletResponse) res, LoginCookie.NAME);
                }
            } else {
                Security.setAnonymousAuth();
            }
            filterChain.doFilter(req, res);
        } finally {
            Security.clearAuth();
        }

    }

    @Override
    public void init(FilterConfig filterConfig) {
    }

    @Override
    public void destroy() {
    }

}