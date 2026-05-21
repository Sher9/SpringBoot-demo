package com.example.filter.sql;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.regex.Pattern;

/**
 * SQL注入检测过滤器
 */
@WebFilter(urlPatterns = "/*", filterName = "sqlInjectFilter")
public class SqlInjectFilter implements Filter {

    // SQL注入攻击模式
    private static final Pattern SQL_INJECT_PATTERN = Pattern.compile(
            "(['\\\"])?\\s*(OR|AND)\\s+[\\d]+\\s*=\\s*[\\d]+(['\\\"])?|" +  // OR 1=1 类型
            "(['\\\"])?\\s*(OR|AND)\\s+true(['\\\"])?|" +  // OR true 类型
            "(['\\\"])?\\s*(OR|AND)\\s+false(['\\\"])?|" +  // OR false 类型
            "(['\\\"])?\\s*(UNION)\\s+(SELECT|ALL|DISTINCT)(['\\\"])?|" +  // UNION SELECT 类型
            "(['\\\"])?\\s*(INSERT|UPDATE|DELETE|DROP|TRUNCATE|ALTER|CREATE|EXEC|EXECUTE)(['\\\"])?|" +  // SQL命令
            "(['\\\"])?\\s*(--|#)(['\\\"])?|" +  // 注释符
            "(['\\\"])?\\s*(\\|\\|)(['\\\"])?|" +  // 逻辑或
            "(['\\\"])?\\s*(\\&\\&)(['\\\"])?|" +  // 逻辑与
            "(['\\\"])?\\s*(SLEEP|BENCHMARK)(['\\\"])?|" +  // 时间盲注
            "(['\\\"])?\\s*(CONCAT|GROUP_CONCAT)(['\\\"])?|" +  // 拼接函数
            "(['\\\"])?\\s*(CHAR|ASCII|SUBSTRING)(['\\\"])?|" +  // 字符函数
            "(['\\\"])?\\s*(FROM|WHERE|HAVING|LIMIT|OFFSET)(['\\\"])?\\s*[\\d]+|" +  // SQL关键字后跟数字
            "(['\\\"])?\\s*(CASE|WHEN|THEN|ELSE|END)(['\\\"])?",  // CASE表达式
            Pattern.CASE_INSENSITIVE
    );

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) 
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        // 检查请求参数
        String queryString = httpRequest.getQueryString();
        if (queryString != null && containsSqlInject(queryString)) {
            httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            httpResponse.getWriter().write("{\"code\":400,\"message\":\"非法请求参数\"}");
            return;
        }

        // 检查表单参数
        for (String parameterName : httpRequest.getParameterMap().keySet()) {
            String[] values = httpRequest.getParameterValues(parameterName);
            if (values != null) {
                for (String value : values) {
                    if (containsSqlInject(value)) {
                        httpResponse.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                        httpResponse.getWriter().write("{\"code\":400,\"message\":\"非法请求参数\"}");
                        return;
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }

    /**
     * 检查是否包含SQL注入攻击
     */
    private boolean containsSqlInject(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }
        return SQL_INJECT_PATTERN.matcher(value).find();
    }

    @Override
    public void destroy() {
    }
}
