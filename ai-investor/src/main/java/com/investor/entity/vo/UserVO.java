package com.investor.entity.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Schema(description = "返回用户信息")
public class UserVO {
    @Schema(description = "用户名")
    private String username;
    @Schema(description = "用户角色")
    private String role;
    @Schema(description = "用户状态")
    private String status;
    @Schema(description = "用户头像")
    private String avatar;
    @Schema(description = "账户余额")
    private BigDecimal balance;
    @Schema(description = "收益率")
    private String profitRate;
    @Schema(description = "用户邮箱")
    private String email;

}