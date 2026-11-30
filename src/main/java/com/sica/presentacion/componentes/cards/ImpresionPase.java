package com.sica.presentacion.componentes.cards;

import com.sica.presentacion.integracion.SicaData;
import com.sica.presentacion.integracion.TemporaryPass;
import javafx.print.PrinterJob;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.transform.Scale;
import javafx.stage.Window;

import java.time.LocalDateTime;
import java.util.function.Consumer;

public final class ImpresionPase {
    private ImpresionPase() {}

    public static void imprimir(Window ventana, TemporaryPass pase, Consumer<String> avisarError) {
        PrinterJob trabajo = PrinterJob.createPrinterJob();
        if (trabajo == null) {
            avisarError.accept("Configura una impresora para imprimir el comprobante.");
            return;
        }
        trabajo.getJobSettings().setJobName("SICA · " + pase.code());
        if (!trabajo.showPrintDialog(ventana)) {
            trabajo.cancelJob();
            return;
        }
        var pagina = trabajo.getJobSettings().getPageLayout();
        var comprobante = preparar(pase, pagina.getPrintableWidth(), pagina.getPrintableHeight());
        if (!trabajo.printPage(pagina, comprobante) || !trabajo.endJob()) {
            trabajo.cancelJob();
            avisarError.accept("No se pudo enviar el comprobante a la impresora.");
        }
    }

    static VBox preparar(TemporaryPass pase, double anchoImprimible, double altoImprimible) {
        var titulo = linea("SICA · Pase temporal de acceso");
        titulo.setFont(Font.font(titulo.getFont().getFamily(), FontWeight.BOLD, 17));
        var persona = pase.person();
        var comprobante = new VBox(9, titulo, linea("Folio: " + pase.code()),
                linea("Trabajador: " + persona.name()), linea("Documento: " + persona.document()),
                linea("Empresa: " + persona.company()), linea("Motivo: " + pase.reason()),
                linea("Aprobó: " + pase.reviewer()),
                linea("Autorización de entrada: desde " + fecha(pase.start()) + " hasta " + fecha(pase.end())),
                linea("Presenta este comprobante en portería al salir. El guarda comprobará el ingreso y registrará la salida en SICA."));
        double ancho = Math.min(anchoImprimible, 320);
        var raiz = new Group(comprobante);
        raiz.setAutoSizeChildren(false);
        new Scene(raiz);
        comprobante.applyCss();
        double alto = comprobante.prefHeight(ancho);
        comprobante.resize(ancho, alto);
        comprobante.layout();
        if (alto > altoImprimible) {
            double escala = altoImprimible / alto;
            comprobante.getTransforms().add(new Scale(escala, escala, 0, 0));
        }
        return comprobante;
    }

    private static Label linea(String texto) {
        var linea = new Label(texto);
        linea.setWrapText(true);
        return linea;
    }

    private static String fecha(LocalDateTime fecha) {
        return fecha.toLocalDate().format(SicaData.DATE) + " " + fecha.toLocalTime().format(SicaData.TIME);
    }
}
