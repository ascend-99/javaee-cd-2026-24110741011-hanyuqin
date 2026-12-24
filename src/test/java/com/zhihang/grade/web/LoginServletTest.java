package com.zhihang.grade.web;

import com.zhihang.grade.util.LoginAttemptService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import javax.servlet.RequestDispatcher;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginServletTest {

    @BeforeEach
    void clear() {
        LoginAttemptService.clear();
    }

    @Test
    void blockedResponseIsGenericForExistingAndUnknownAccounts() throws Exception {
        String ip = "10.0.0.9";
        for (String username : new String[]{"student", "no_such_user"}) {
            String key = ip + "|" + username;
            for (int i = 0; i < 5; i++) {
                LoginAttemptService.recordFailure(key);
            }
            assertTrue(LoginAttemptService.isBlocked(key));

            RequestCapture request = new RequestCapture(ip, username);
            ResponseCapture response = new ResponseCapture();
            new LoginServlet().doPost(request.request, response.response);

            assertEquals(429, response.status);
            assertEquals("登录失败次数过多，请 5 分钟后再试", request.attributes.get("error"));
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (!type.isPrimitive()) return null;
        if (type == boolean.class) return false;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        return 0;
    }

    private static final class RequestCapture {
        final Map<String, Object> attributes = new HashMap<>();
        final HttpServletRequest request;

        RequestCapture(String ip, String username) {
            RequestDispatcher dispatcher = (RequestDispatcher) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[]{RequestDispatcher.class},
                    (proxy, method, args) -> defaultValue(method.getReturnType()));
            request = (HttpServletRequest) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[]{HttpServletRequest.class},
                    (proxy, method, args) -> {
                        switch (method.getName()) {
                            case "getParameter":
                                if ("username".equals(args[0])) return username;
                                if ("password".equals(args[0])) return "any-password";
                                return null;
                            case "getRemoteAddr":
                                return ip;
                            case "setAttribute":
                                attributes.put((String) args[0], args[1]);
                                return null;
                            case "getAttribute":
                                return attributes.get(args[0]);
                            case "getRequestDispatcher":
                                return dispatcher;
                            case "getContextPath":
                                return "";
                            default:
                                return defaultValue(method.getReturnType());
                        }
                    });
        }
    }

    private static final class ResponseCapture {
        int status = 200;
        final HttpServletResponse response;

        ResponseCapture() {
            response = (HttpServletResponse) Proxy.newProxyInstance(
                    getClass().getClassLoader(),
                    new Class<?>[]{HttpServletResponse.class},
                    (proxy, method, args) -> {
                        if ("setStatus".equals(method.getName())) {
                            status = (Integer) args[0];
                            return null;
                        }
                        return defaultValue(method.getReturnType());
                    });
        }
    }
}
