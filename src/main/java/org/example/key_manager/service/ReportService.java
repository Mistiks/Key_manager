package org.example.key_manager.service;

import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.example.key_manager.entity.AccessKey;
import org.example.key_manager.entity.Organization;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.List;

@Service
public class ReportService {

    public void generateOrganizationReport(List<Organization> organizations, File file) throws IOException {
        try (XWPFDocument document = new XWPFDocument();
             FileOutputStream out = new FileOutputStream(file)) {

            XWPFParagraph title = document.createParagraph();
            XWPFRun run = title.createRun();
            run.setText("Отчёт по организациям");
            run.setBold(true);
            run.setFontSize(16);

            XWPFTable table = document.createTable();
            table.getRow(0).getCell(0).setText("Название");

            for (Organization org : organizations) {
                XWPFTableRow row = table.createRow();
                row.getCell(0).setText(org.getName());
            }

            document.write(out);
        }
    }

    public void generateAccessKeyReport(List<AccessKey> keys, File file) throws IOException {
        try (XWPFDocument document = new XWPFDocument();
             FileOutputStream out = new FileOutputStream(file)) {

            XWPFParagraph title = document.createParagraph();
            XWPFRun run = title.createRun();
            run.setText("Отчёт по ключам");
            run.setBold(true);
            run.setFontSize(16);

            XWPFTable table = document.createTable();

            XWPFTableRow header = table.getRow(0);
            header.getCell(0).setText("Организация");
            header.addNewTableCell().setText("Ключ");
            header.addNewTableCell().setText("Начало");
            header.addNewTableCell().setText("Конец");
            header.addNewTableCell().setText("Статус");

            for (AccessKey k : keys) {
                XWPFTableRow row = table.createRow();

                row.getCell(0).setText(k.getOrganization().getName());
                row.getCell(1).setText(k.getKey().toString());
                row.getCell(2).setText(k.getStartDate().toString());
                row.getCell(3).setText(k.getEndDate().toString());
                row.getCell(4).setText(
                        Boolean.TRUE.equals(k.getBlocked()) ? "Заблокирован" : "Активен"
                );
            }

            document.write(out);
        }
    }
}
