package com.livebar.reservation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class SpaController {

    // React Routerが管理する画面URLを
    // index.htmlへフォワードする
    @GetMapping({
        // 認証関連画面
        "/login",
        "/register",

        // 一般ユーザー向け予約画面
        "/reservations/new",
        "/reservations/confirm",
        "/reservations/complete",
        "/my-reservations",
        "/reservations/{id}",
        "/reservations/{id}/edit",

        // 管理者向け画面
        "/admin",
        "/admin/users",
        "/admin/reservations",
        "/admin/reservations/{reservationId}",
        "/admin/reservations/{reservationId}/edit",

        // レギュラーバンド管理画面
        "/admin/regular-band-schedules",
        "/admin/regular-band-schedules/new",
        "/admin/regular-band-schedules/{id}/edit",

        // React共通エラー画面
        "/error"
    })
    public String forwardToIndex() {

        return "forward:/index.html";
    }
}