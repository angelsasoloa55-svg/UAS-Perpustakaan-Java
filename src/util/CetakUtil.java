package util;

import java.awt.*;
import java.text.MessageFormat;
import javax.swing.*;

public class CetakUtil {
    public static void tampilkanPratinjau(Component parent, String judulJendela, String htmlKonten) {
        JDialog dialog = new JDialog(SwingUtilities.getWindowAncestor(parent), judulJendela, Dialog.ModalityType.APPLICATION_MODAL);
        JEditorPane editor = new JEditorPane("text/html", htmlKonten);
        editor.setEditable(false);
        editor.setCaretPosition(0);

        JButton btnCetak = new JButton("Cetak / Simpan PDF");
        JButton btnTutup = new JButton("Tutup");

        btnCetak.addActionListener(e -> {
            try {
                if (editor.print(null, new MessageFormat("Halaman {0}"))) {
                    JOptionPane.showMessageDialog(dialog, "Dokumen berhasil dicetak / disimpan ke PDF!");
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Gagal mencetak: " + ex.getMessage());
            }
        });
        btnTutup.addActionListener(e -> dialog.dispose());

        JPanel panelTombol = new JPanel();
        panelTombol.add(btnCetak);
        panelTombol.add(btnTutup);

        dialog.add(new JScrollPane(editor), BorderLayout.CENTER);
        dialog.add(panelTombol, BorderLayout.SOUTH);
        dialog.setSize(680, 720);
        dialog.setLocationRelativeTo(parent);
        dialog.setVisible(true);
    }
}
