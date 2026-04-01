package com.mude.pdf.core.test.base;

import cn.afterturn.easypoi.excel.annotation.Excel;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serializable;

@Setter
@Getter
@ToString
public class  DonationInfo implements Serializable {

    @Excel(name = "标题")
    private String title;

    @Excel(name = "名称")
    private String name;

    @Excel(name = "作者")
    private String author;

    @Excel(name = "捐赠人")
    private String donator;

    @Excel(name = "时间")
    private String datetime;


}
