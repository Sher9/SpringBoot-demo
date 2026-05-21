package com.example.filter.xss;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletRequestWrapper;
import java.util.regex.Pattern;

/**
 * XSS攻击防护请求包装器
 */
public class XssHttpServletRequestWrapper extends HttpServletRequestWrapper {

    private static final Pattern[] XSS_PATTERNS = {
            Pattern.compile("<script>(.*?)</script>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("src[\r\n]*=[\r\n]*\\'(.*?)\\'", Pattern.CASE_INSENSITIVE),
            Pattern.compile("src[\r\n]*=[\r\n]*\\\"(.*?)\\\"", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</script>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<script(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("eval\\((.*?)\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("expression\\((.*?)\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("javascript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("vbscript:", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onload(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onclick(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onfocus(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onblur(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onmouseover(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onmouseout(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onkeydown(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onkeypress(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onkeyup(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onsubmit(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onreset(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onselect(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("onchange(.*?)=", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<iframe(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</iframe>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<frame(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</frame>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<object(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</object>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<embed(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</embed>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<applet(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</applet>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<body(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</body>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<link(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</link>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("<style(.*?)>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("</style>", Pattern.CASE_INSENSITIVE),
            Pattern.compile("alert\\((.*?)\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("confirm\\((.*?)\\)", Pattern.CASE_INSENSITIVE),
            Pattern.compile("prompt\\((.*?)\\)", Pattern.CASE_INSENSITIVE)
    };

    public XssHttpServletRequestWrapper(HttpServletRequest request) {
        super(request);
    }

    @Override
    public String getParameter(String name) {
        String value = super.getParameter(name);
        return sanitize(value);
    }

    @Override
    public String[] getParameterValues(String name) {
        String[] values = super.getParameterValues(name);
        if (values == null) {
            return null;
        }
        for (int i = 0; i < values.length; i++) {
            values[i] = sanitize(values[i]);
        }
        return values;
    }

    @Override
    public String getHeader(String name) {
        String value = super.getHeader(name);
        // 不对Content-Type等关键头进行转义，避免影响MIME类型解析
        if ("Content-Type".equalsIgnoreCase(name) || 
            "Content-Disposition".equalsIgnoreCase(name) ||
            "Accept".equalsIgnoreCase(name) ||
            "Accept-Encoding".equalsIgnoreCase(name)) {
            return value;
        }
        return sanitize(value);
    }

    /**
     * 清理XSS攻击代码
     */
    private String sanitize(String value) {
        if (value == null) {
            return null;
        }
        String result = value;
        for (Pattern pattern : XSS_PATTERNS) {
            result = pattern.matcher(result).replaceAll("");
        }
        // HTML实体编码
        result = htmlEncode(result);
        return result;
    }

    /**
     * HTML实体编码
     */
    private String htmlEncode(String value) {
        if (value == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            switch (c) {
                case '<':
                    sb.append("&lt;");
                    break;
                case '>':
                    sb.append("&gt;");
                    break;
                case '&':
                    sb.append("&amp;");
                    break;
                case '"':
                    sb.append("&quot;");
                    break;
                case '\'':
                    sb.append("&#x27;");
                    break;
                case '/':
                    sb.append("&#x2F;");
                    break;
                default:
                    sb.append(c);
            }
        }
        return sb.toString();
    }
}
