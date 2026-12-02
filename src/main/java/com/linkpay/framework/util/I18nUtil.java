package com.linkpay.framework.util;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.text.MessageFormat;
import java.util.Locale;
import java.util.Properties;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

/**
 * 国际化工具类
 *
 * @project linkpay-posp
 * @author CHAN
 * @date 2025-12-27
 */
public class I18nUtil {

    /**
     * 资源文件基础名称
     */
    private static final String BASE_NAME = "i18n.messages";

    /**
     * 当前语言环境，默认为中文
     */
    private static Locale currentLocale;

    /**
     * 资源束对象
     */
    private static ResourceBundle resourceBundle;

    static {
        // 从配置文件中读取默认语言设置
        currentLocale = loadDefaultLocale();
        // 初始化资源束
        loadResourceBundle();
    }

    /**
     * 从配置文件加载默认语言环境
     *
     * @return 语言环境
     */
    private static Locale loadDefaultLocale() {
        try {
            InputStream is = I18nUtil.class.getClassLoader().getResourceAsStream("i18n.properties");
            if (is != null) {
                Properties props = new Properties();
                props.load(is);
                String locale = props.getProperty("system.locale", "en_US");
                is.close();

                if (locale.contains("_")) {
                    String[] parts = locale.split("_");
                    return new Locale(parts[0], parts[1]);
                } else {
                    return new Locale(locale);
                }
            }
        } catch (Exception e) {
            // 配置文件加载失败，使用默认中文
        }
        return Locale.ENGLISH;
    }

    /**
     * 加载资源束
     */
    private static void loadResourceBundle() {
        try {
            resourceBundle = ResourceBundle.getBundle(BASE_NAME, currentLocale,
                new UTF8Control());
        } catch (Exception e) {
            // 如果加载失败，使用默认的中文语言环境
            try {
                resourceBundle = ResourceBundle.getBundle(BASE_NAME,
                    Locale.ENGLISH, new UTF8Control());
            } catch (Exception ex) {
                // 最后的fallback
                resourceBundle = ResourceBundle.getBundle(BASE_NAME, currentLocale);
            }
        }
    }

    /**
     * 设置语言环境
     *
     * @param locale 语言环境
     */
    public static void setLocale(Locale locale) {
        if (locale != null && !locale.equals(currentLocale)) {
            currentLocale = locale;
            loadResourceBundle();
        }
    }

    /**
     * 设置语言环境（通过语言代码）
     *
     * @param language 语言代码，如 "zh_CN", "en_US"
     */
    public static void setLocale(String language) {
        if (language == null || language.trim().isEmpty()) {
            return;
        }

        Locale locale;
        if (language.contains("_")) {
            String[] parts = language.split("_");
            locale = new Locale(parts[0], parts[1]);
        } else {
            locale = new Locale(language);
        }
        setLocale(locale);
    }

    /**
     * 获取国际化消息
     *
     * @param key 消息键
     * @return 国际化消息
     */
    public static String getMessage(String key) {
        try {
            return resourceBundle.getString(key);
        } catch (Exception e) {
            return key;
        }
    }

    /**
     * 获取国际化消息（带参数）
     *
     * @param key 消息键
     * @param args 参数
     * @return 国际化消息
     */
    public static String getMessage(String key, Object... args) {
        try {
            String pattern = resourceBundle.getString(key);
            return MessageFormat.format(pattern, args);
        } catch (Exception e) {
            return key;
        }
    }

    /**
     * 获取当前语言环境
     *
     * @return 当前语言环境
     */
    public static Locale getCurrentLocale() {
        return currentLocale;
    }

    /**
     * 判断是否为中文环境
     *
     * @return true-中文环境，false-其他环境
     */
    public static boolean isZhCN() {
        return Locale.SIMPLIFIED_CHINESE.equals(currentLocale)
            || Locale.CHINESE.equals(currentLocale)
            || "zh".equalsIgnoreCase(currentLocale.getLanguage());
    }

    /**
     * 判断是否为英文环境
     *
     * @return true-英文环境，false-其他环境
     */
    public static boolean isEnUS() {
        return Locale.US.equals(currentLocale)
            || Locale.ENGLISH.equals(currentLocale)
            || "en".equalsIgnoreCase(currentLocale.getLanguage());
    }

    /**
     * UTF-8编码的ResourceBundle控制器
     * 用于支持直接读取UTF-8编码的properties文件
     */
    private static class UTF8Control extends ResourceBundle.Control {
        @Override
        public ResourceBundle newBundle(String baseName, Locale locale,
                String format, ClassLoader loader, boolean reload)
                throws IllegalAccessException, InstantiationException, IOException {

            String bundleName = toBundleName(baseName, locale);
            String resourceName = toResourceName(bundleName, "properties");

            InputStream stream = null;
            if (reload) {
                java.net.URL url = loader.getResource(resourceName);
                if (url != null) {
                    java.net.URLConnection connection = url.openConnection();
                    if (connection != null) {
                        connection.setUseCaches(false);
                        stream = connection.getInputStream();
                    }
                }
            } else {
                stream = loader.getResourceAsStream(resourceName);
            }

            if (stream != null) {
                try {
                    // 使用UTF-8编码读取properties文件
                    return new PropertyResourceBundle(
                        new InputStreamReader(stream, StandardCharsets.UTF_8));
                } finally {
                    stream.close();
                }
            }
            return null;
        }
    }
}
