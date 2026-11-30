package com.sica.presentacion.componentes.cards;

import com.sica.presentacion.componentes.branding.Portrait;

import static com.sica.presentacion.componentes.ElementosUi.*;

public final class TarjetaPerfil extends Tarjeta {
    private final Portrait portrait;

    public TarjetaPerfil(String title, String nombre, String rol, int retrato, byte[] foto) {
        super("white");
        getStyleClass().add("compact-profile");
        portrait = new Portrait(nombre, retrato, 42, foto);
        getChildren().addAll(label(title, "card-kicker"),
                row(12, portrait, textBlock(nombre, rol)));
    }

    public void actualizarFoto(byte[] foto) { portrait.actualizarFoto(foto); }
}
