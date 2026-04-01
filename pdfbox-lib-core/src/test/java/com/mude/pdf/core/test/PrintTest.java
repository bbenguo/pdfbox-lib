package com.mude.pdf.core.test;

import com.mude.pdf.core.print.PdfPrintService;
import org.junit.jupiter.api.Test;

import javax.print.PrintService;
import java.util.List;

public class PrintTest {

    @Test
    public void getPrintTest() {
        PdfPrintService printService = new PdfPrintService();
        List<PdfPrintService.LocalPrintService> services = printService.getLocalPrintServices();
        services.forEach(System.out::println);
    }

    @Test
    public void getPrintByNameTest() {
        String name = "Canon G3030 series";
        PdfPrintService printService = new PdfPrintService();
        PrintService service = printService.getPrintService(name);
        System.out.println(service);
    }
}
