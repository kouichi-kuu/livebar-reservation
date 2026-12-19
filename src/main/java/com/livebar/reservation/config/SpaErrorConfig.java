package com.livebar.reservation.config;

import java.util.List;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerExceptionResolver;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Configuration
public class SpaErrorConfig implements WebMvcConfigurer {

    @Override
    public void extendHandlerExceptionResolvers(
            List<HandlerExceptionResolver> resolvers
    ) {

        resolvers.add(0, (request, response, handler, exception) -> {

            // 存在しないリソースへのアクセスのみ対象
            if (!(exception instanceof NoResourceFoundException)) {
                return null;
            }

            // GETリクエストのみ対象
            if (!"GET".equals(request.getMethod())) {
                return null;
            }

            // リクエストURLの取得
            String path = request.getRequestURI()
                    .substring(request.getContextPath().length());

            // REST APIは対象外
            if (path.equals("/api")
                    || path.startsWith("/api/")) {
                return null;
            }

            // 静的ファイルは対象外
            if (path.equals("/assets")
                    || path.startsWith("/assets/")
                    || path.contains(".")) {
                return null;
            }

            // エラー処理URLは対象外
            // リダイレクトループを防止
            if (path.equals("/error")
                    || path.equals("/server-error")) {
                return null;
            }

            // HTMLを要求するリクエストのみ対象
            String accept = request.getHeader("Accept");

            if (accept == null
                    || !accept.contains("text/html")) {
                return null;
            }

            // React共通404エラー画面へリダイレクト
            return new ModelAndView(
                "redirect:/error?status=404"
            );
        });
    }
}