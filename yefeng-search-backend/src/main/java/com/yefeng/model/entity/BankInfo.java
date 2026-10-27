package com.yefeng.model.entity;

import lombok.Data;
import org.apache.fesod.sheet.annotation.ExcelProperty;

@Data
public class BankInfo {
    @ExcelProperty("银行代码")
    private String bankCode;

    @ExcelProperty("银行名称")
    private String bankName;

    @ExcelProperty("区域代码")
    private String reginCode;

    @ExcelProperty("区域")
    private String regin;

    @ExcelProperty("联行号")
    private String branchCode;

    @ExcelProperty("联行")
    private String branch;
}
