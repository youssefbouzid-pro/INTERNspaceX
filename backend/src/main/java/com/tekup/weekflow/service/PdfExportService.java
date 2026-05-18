package com.tekup.weekflow.service;

import com.tekup.weekflow.model.DayPlan;
import com.tekup.weekflow.model.ScheduledBlock;
import com.tekup.weekflow.model.WeeklyPlan;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PdfExportService {

    private final WeeklySchedulerService schedulerService;

    public byte[] exportWeeklyReport(String userId, java.time.LocalDate weekStart) throws Exception {
        WeeklyPlan plan = schedulerService.getPlan(userId, weekStart)
                .orElseGet(() -> schedulerService.generatePlan(userId, weekStart));

        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        PdfWriter writer = new PdfWriter(baos);
        PdfDocument pdf = new PdfDocument(writer);
        Document doc = new Document(pdf);

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        doc.add(new Paragraph("WeekFlow — Weekly Report")
                .setFontSize(18).setBold());
        doc.add(new Paragraph("Week: " + plan.getWeekStart().format(fmt)
                + " — " + plan.getWeekEnd().format(fmt)));
        doc.add(new Paragraph("Total scheduled: " + (plan.getTotalScheduledMinutes() / 60) + "h "
                + (plan.getTotalScheduledMinutes() % 60) + "m"));

        for (DayPlan day : plan.getDays()) {
            doc.add(new Paragraph(day.getDayName() + " (" + day.getDate().format(fmt) + ")")
                    .setBold().setMarginTop(12));
            if (day.getBlocks().isEmpty()) {
                doc.add(new Paragraph("No tasks scheduled."));
                continue;
            }
            Table table = new Table(UnitValue.createPercentArray(new float[]{3, 1, 1}))
                    .useAllAvailableWidth();
            table.addHeaderCell("Task");
            table.addHeaderCell("Duration");
            table.addHeaderCell("Priority");
            for (ScheduledBlock block : day.getBlocks()) {
                table.addCell(block.getTaskTitle());
                table.addCell((block.getDurationMinutes() / 60) + "h " + (block.getDurationMinutes() % 60) + "m");
                table.addCell(block.getPriority().name());
            }
            doc.add(table);
        }

        doc.close();
        return baos.toByteArray();
    }
}
