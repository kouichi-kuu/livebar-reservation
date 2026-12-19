
package com.livebar.reservation.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class RegisterRequest {

    // 氏名
    @NotBlank(message = "氏名を入力してください")
    @Size(max = 100, message = "氏名は100文字以内で入力してください")
    private String name;

    // メールアドレス
    @NotBlank(message = "メールアドレスを入力してください")
    @Email(message = "正しいメールアドレスを入力してください")
    @Size(max = 255, message = "メールアドレスは255文字以内で入力してください")
    private String email;

    // パスワード
    @NotBlank(message = "パスワードを入力してください")
    @Size(min = 8, max = 20,
          message = "パスワードは8文字以上20文字以内で入力してください")
    @Pattern(regexp = "^[a-zA-Z0-9]+$",
             message = "パスワードは半角英数字で入力してください")
    private String password;

    // 確認用パスワード
    @NotBlank(message = "確認用パスワードを入力してください")
    private String confirmPassword;

    // Getter / Setter
    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }
}