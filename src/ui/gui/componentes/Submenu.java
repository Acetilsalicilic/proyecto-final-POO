package ui.gui.componentes;

import javax.swing.*;
import java.awt.*;

public abstract class Submenu extends JPanel {
    protected JTabbedPane tabs = new JTabbedPane();
    public Submenu() {
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);
    }

    /** Permite que los accesos rápidos del menú principal abran una subpestaña concreta. */
    public void seleccionarPestana(int indice) {
        if (indice >= 0 && indice < tabs.getTabCount())
            tabs.setSelectedIndex(indice);
    }
}
