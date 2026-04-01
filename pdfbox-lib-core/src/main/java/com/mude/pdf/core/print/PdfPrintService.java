package com.mude.pdf.core.print;

import lombok.AllArgsConstructor;
import lombok.Data;
import org.apache.commons.lang3.ObjectUtils;
import org.apache.commons.lang3.StringUtils;

import javax.print.PrintService;
import javax.print.PrintServiceLookup;
import java.awt.print.PrinterJob;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PdfPrintService {

    public List<Printer> getPrinters() {
        List<LocalPrintService> services = getLocalPrintServices();
        return services.stream().map(item -> new Printer(item.getService().getName(), item.isDefault())).collect(Collectors.toList());
    }

    public List<LocalPrintService> getLocalPrintServices() {
        PrintService defaultPrintService = PrintServiceLookup.lookupDefaultPrintService();
        PrintService[] printServices = PrinterJob.lookupPrintServices();
        if (printServices == null || printServices.length == 0) {
            throw new RuntimeException("获取本地打印机失败，请联系管理员！");
        }
        return Arrays.stream(printServices)
                .map(item -> new LocalPrintService(item, defaultPrintService != null && StringUtils.equals(defaultPrintService.getName(), item.getName())))
                .sorted()
                .collect(Collectors.toList());
    }

    public PrintService getPrintService(String name) {
        List<LocalPrintService> services = getLocalPrintServices();
        LocalPrintService localPrintService = services.stream().filter(item -> StringUtils.equals(name, item.getService().getName())).findFirst().orElse(null);
        if (localPrintService == null) {
            throw new RuntimeException("没有找到对应的打印机。 打印机：" + name);
        }
        return localPrintService.getService();
    }


    @Data
    @AllArgsConstructor
    public static class Printer implements Comparable<Printer> {
        private String name;
        private boolean isDefault;

        @Override
        public int compareTo(Printer o) {
            if (o.isDefault != isDefault) {
                return ObjectUtils.compare(o.isDefault, isDefault);
            }
            return ObjectUtils.compare(o.getName(), getName());
        }
    }

    @Data
    @AllArgsConstructor
    public static class LocalPrintService implements Comparable<LocalPrintService> {
        private PrintService service;
        private boolean isDefault;


        @Override
        public int compareTo(LocalPrintService o) {
            if (o.isDefault != isDefault) {
                return ObjectUtils.compare(o.isDefault, isDefault);
            }
            return ObjectUtils.compare(o.getService().getName(),getService().getName());
        }
    }
}
