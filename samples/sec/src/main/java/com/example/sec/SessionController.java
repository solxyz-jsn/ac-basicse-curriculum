package com.example.sec;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/** レッスン 3。パスワードの確認は省いている。Spring Security を使えば、good の形は自動で行われる */
@RestController
class SessionController {
    @GetMapping("/login")
    String loginPage(HttpSession session) {
        return "ログイン画面";
    }

    // #region login
    @PostMapping("/bad/login")
    String badLogin(@RequestParam String id, HttpSession session) {
        session.setAttribute("user", id);          // 番号は、ログインの前のまま
        return id + " さん、こんにちは";
    }

    @PostMapping("/good/login")
    String goodLogin(@RequestParam String id, HttpServletRequest request) {
        request.getSession();
        request.changeSessionId();                 // ログインしたら、番号を新しくする
        request.getSession().setAttribute("user", id);
        return id + " さん、こんにちは";
    }
    // #endregion login

    // #region logout
    @PostMapping("/bad/logout")
    String badLogout() {
        return "ログアウトしました";                  // 画面を変えただけ。サーバーは、まだ覚えている
    }

    @PostMapping("/good/logout")
    String goodLogout(HttpSession session) {
        session.invalidate();                      // サーバーの側を消す
        return "ログアウトしました";
    }
    // #endregion logout

    @GetMapping("/me")
    String me(HttpServletRequest request) {
        HttpSession session = request.getSession(false);
        Object user = session == null ? null : session.getAttribute("user");
        return user == null ? "ログインしていません" : user + " さんの画面";
    }
}
