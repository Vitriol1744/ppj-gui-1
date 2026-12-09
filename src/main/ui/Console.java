package main.ui;

import main.MainWindow;

import javax.swing.*;
import javax.swing.text.BadLocationException;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import javax.swing.text.StyledDocument;
import java.awt.*;
import java.util.Locale;
import java.util.function.Function;

public class Console extends JPanel
{
    private static Console instance = null;
    JTextPane logPane;
    public Console() throws Exception {
        if (instance != null)
            throw new Exception("Only one instance of Console is allowed");
        instance = this;

        logPane = new JTextPane();
        logPane.setEditable(false);

        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Console"));
        setPreferredSize(new Dimension(700, 140));
        add(new JScrollPane(logPane), BorderLayout.CENTER);
    }

    public static Console get() { return instance ; }

    private void log(String message, Color fg, Color bg)
    {
        // Swing components are not thread safe and must always be updated on the EDT(Event Dispatch Thread)
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = logPane.getStyledDocument();
            SimpleAttributeSet attrs = new SimpleAttributeSet();
            if (fg != null)
                StyleConstants.setForeground(attrs, fg);
            if (bg != null)
                StyleConstants.setBackground(attrs, bg);

            try {
                doc.insertString(doc.getLength(), message + "\n", attrs);
                logPane.setCaretPosition(doc.getLength());
            } catch (BadLocationException e) {
                e.printStackTrace();
            }
        });
    }
    private void log(String message, MainWindow.LogLevel level)
    {
        //TODO(v1tr10l7): Logging to file or stdio before pane is ready?
        if (level == null)
        {
            log(message, null, null);
            return;
        }

        Color levelFg;
        Color levelBg = null;
        switch (level)
        {
            case TRACE -> levelFg = Color.GREEN;
            case INFO -> levelFg = Color.CYAN;
            case WARNING -> levelFg = Color.ORANGE;
            case ERROR -> levelFg = Color.RED;
            default -> levelFg = null;
        }

        // helper lambda function to convert LogLevel enum to PascalCase string
        Function<MainWindow.LogLevel, String> toPascalCase = lvl -> {

            String lower = lvl.name().toLowerCase(Locale.ROOT);
            return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
        };

        String formattedLevel = "[" + toPascalCase.apply(level) + "]";
        SwingUtilities.invokeLater(() -> {
            StyledDocument doc = logPane.getStyledDocument();
            SimpleAttributeSet levelAttrs = new SimpleAttributeSet();
            if (levelFg != null)
                StyleConstants.setForeground(levelAttrs, levelFg);

            SimpleAttributeSet messageAttrs = new SimpleAttributeSet();
            StyleConstants.setForeground(messageAttrs, logPane.getForeground());

            try
            {
                doc.insertString(doc.getLength(), formattedLevel, levelAttrs);
                doc.insertString(doc.getLength(), ": " + message + "\n", messageAttrs);
                logPane.setCaretPosition(doc.getLength());
            }
            catch (BadLocationException e)
            {
                e.printStackTrace();
            }
        });
    }
    public void trace(String message)
    {
        log(message, MainWindow.LogLevel.TRACE);
    }
    public void info(String message)
    {
        log(message, MainWindow.LogLevel.INFO);
    }
    public void warning(String message)
    {
        log(message, MainWindow.LogLevel.WARNING);
    }
    public void error(String message)
    {
        log(message, MainWindow.LogLevel.ERROR);
    }
}
