package com.github.whittlec.testplans.core;

import com.openhtmltopdf.pdfboxout.PdfRendererBuilder;
import org.asciidoctor.Asciidoctor;
import org.asciidoctor.OptionsBuilder;
import org.asciidoctor.SafeMode;
import org.commonmark.Extension;
import org.commonmark.ext.gfm.tables.TablesExtension;
import org.commonmark.parser.Parser;
import org.commonmark.renderer.html.HtmlRenderer;
import org.jsoup.Jsoup;
import org.jsoup.helper.W3CDom;
import org.jsoup.nodes.Document;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

/**
 * Converts Markdown or AsciiDoc test plan documents to HTML or PDF.
 */
public class DocumentConverter {

    private static volatile Asciidoctor asciidoctor;

    /**
     * Converts a Markdown or AsciiDoc document to a complete HTML document.
     */
    public String toHtml(String document, OutputFormat sourceFormat) {
        if (sourceFormat == OutputFormat.MARKDOWN) {
            return markdownToHtml(document);
        }
        if (sourceFormat == OutputFormat.ASCIIDOC) {
            return asciidocToHtml(document);
        }
        throw new IllegalArgumentException(
                "Source format must be markdown or asciidoc.");
    }

    /**
     * Converts a Markdown or AsciiDoc document to a PDF document.
     */
    public byte[] toPdf(String document, OutputFormat sourceFormat) {
        return htmlToPdf(toHtml(document, sourceFormat));
    }

    /**
     * Converts an HTML document to a PDF document.
     */
    public byte[] htmlToPdf(String html) {
        try {
            String safeHtml = html.replaceAll("@import\\s+(?:url\\()?[\"']?https?://[^;]*;", "");
            Document soup = Jsoup.parse(safeHtml);
            for (org.jsoup.nodes.Element link : soup.select("link[href]")) {
                String href = link.attr("href");
                if (href.startsWith("http:") || href.startsWith("https:") || href.startsWith("//")) {
                    link.remove();
                }
            }
            soup.outputSettings()
                    .syntax(Document.OutputSettings.Syntax.xml)
                    .charset(StandardCharsets.UTF_8);
            org.w3c.dom.Document w3cDocument = new W3CDom().fromJsoup(soup);

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            PdfRendererBuilder builder = new PdfRendererBuilder();
            builder.useFastMode();
            builder.withW3cDocument(w3cDocument, null);
            builder.toStream(out);
            builder.run();
            return out.toByteArray();
        } catch (Exception e) {
            throw new TestPlanException("Cannot create PDF: " + e.getMessage(), e);
        }
    }

    private String markdownToHtml(String markdown) {
        List<Extension> tables = Collections.singletonList(TablesExtension.create());
        Parser parser = Parser.builder()
                .extensions(tables)
                .build();
        HtmlRenderer renderer = HtmlRenderer.builder()
                .extensions(tables)
                .build();
        String body = renderer.render(parser.parse(markdown));
        String title = extractTitle(markdown);
        return "<!DOCTYPE html>\n"
                + "<html>\n"
                + "<head>\n"
                + "<meta charset=\"UTF-8\">\n"
                + "<title>" + escapeHtml(title) + "</title>\n"
                + "</head>\n"
                + "<body>\n"
                + body
                + "</body>\n"
                + "</html>\n";
    }

    private static String extractTitle(String markdown) {
        String trimmed = markdown.trim();
        if (trimmed.startsWith("# ")) {
            int end = trimmed.indexOf('\n');
            return (end > 0 ? trimmed.substring(2, end) : trimmed.substring(2)).trim();
        }
        return "Test Plan";
    }

    private static String escapeHtml(String value) {
        return value.replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;");
    }

    private String asciidocToHtml(String asciidoc) {
        try {
            return getAsciidoctor().convert(asciidoc, OptionsBuilder.options()
                    .headerFooter(true)
                    .safe(SafeMode.SAFE)
                    .get());
        } catch (RuntimeException e) {
            throw new TestPlanException("Cannot convert AsciiDoc: " + e.getMessage(), e);
        }
    }

    private static Asciidoctor getAsciidoctor() {
        Asciidoctor instance = asciidoctor;
        if (instance == null) {
            synchronized (DocumentConverter.class) {
                instance = asciidoctor;
                if (instance == null) {
                    instance = Asciidoctor.Factory.create();
                    asciidoctor = instance;
                }
            }
        }
        return instance;
    }
}
