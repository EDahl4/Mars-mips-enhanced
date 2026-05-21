package mars.venus;

import mars.Globals;
import mars.Settings;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import static mars.venus.SettingsHighlightingAction.*;


/*
Copyright (c) 2003-2006,  Pete Sanderson and Kenneth Vollmar

Developed by Pete Sanderson (psanderson@otterbein.edu)
and Kenneth Vollmar (kenvollmar@missouristate.edu)

Permission is hereby granted, free of charge, to any person obtaining
a copy of this software and associated documentation files (the
"Software"), to deal in the Software without restriction, including
without limitation the rights to use, copy, modify, merge, publish,
distribute, sublicense, and/or sell copies of the Software, and to
permit persons to whom the Software is furnished to do so, subject
to the following conditions:

The above copyright notice and this permission notice shall be
included in all copies or substantial portions of the Software.

THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND,
EXPRESS OR IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF
MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT.
IN NO EVENT SHALL THE AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR
ANY CLAIM, DAMAGES OR OTHER LIABILITY, WHETHER IN AN ACTION OF
CONTRACT, TORT OR OTHERWISE, ARISING FROM, OUT OF OR IN CONNECTION
WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE SOFTWARE.

(MIT license, http://www.opensource.org/licenses/mit-license.html)
*/

/**
 * Action class for the Settings menu item for table row height settings.
 */
public class SettingsTableSizeAdjusterAction extends GuiAction {
    JDialog tableSizeDialog;
    private final int defaultTableSize = 16;
    static int textTableSize;
    static int dataTableSize;
    static int registerTableSize;
    static int IOFontSize;
    JSlider registerSizeSelector;
    JSlider textSizeSelector;
    JSlider dataSizeSelector;
    JSlider IOFontSizeSelector;
    JSpinner registerSizeSpinner;
    JSpinner textSizeSpinner;
    JSpinner dataSizeSpinner;
    JSpinner IOFontSizeSpinner;

    /**
     *  Create a new SettingsTableSizeAdjusterAction.  Has all the GuiAction parameters.
     */
    public SettingsTableSizeAdjusterAction(String name, Icon icon, String descrip,
                                             Integer mnemonic, KeyStroke accel, VenusUI gui) {
        super(name, icon, descrip, mnemonic, accel, gui);
    }

    /**
     *  When this action is triggered, launch a dialog to view and modify
     *  table settings.
     */
    public void actionPerformed(ActionEvent e) {
        tableSizeDialog = new JDialog(Globals.getGui(), "Table Size Adjuster", true);
        tableSizeDialog.setContentPane(buildDialogPanel());
        tableSizeDialog.setDefaultCloseOperation(
                JDialog.DO_NOTHING_ON_CLOSE);
        tableSizeDialog.addWindowListener(
                new WindowAdapter() {
                    public void windowClosing(WindowEvent we) {
                        closeDialog();
                    }
                });
        tableSizeDialog.pack();
        tableSizeDialog.setLocationRelativeTo(Globals.getGui());
        tableSizeDialog.setVisible(true);
    }
    // The dialog box that appears when menu item is selected.
    private JPanel buildDialogPanel() {
        Settings settings = Globals.getSettings();
        registerTableSize = settings.getRegisterAndCoprocessorRowSize();
        dataTableSize = settings.getDataSegmentRowSize();
        textTableSize = settings.getTextSegmentRowSize();
        IOFontSize = settings.getFontByPosition(Settings.IO_PANE_FONT).getSize();

        JPanel contents = new JPanel(new BorderLayout(20, 20));
        contents.setBorder(new EmptyBorder(10, 10, 10, 10));
        JPanel labelComponents = new JPanel(new GridLayout(4, 1));
        JPanel sliderComponents = new JPanel(new GridLayout(4, 1));
        JPanel spinnerComponents = new JPanel(new GridLayout(4, 1));


        JLabel registerLabel = new JLabel("Register Table Size:");
        labelComponents.add(registerLabel);
        JLabel textLabel = new JLabel("Text Table Size:");
        labelComponents.add(textLabel);
        JLabel dataLabel = new JLabel("Data Table Size:");
        labelComponents.add(dataLabel);
        JLabel ioLabel = new JLabel("I/O Font Size:");
        labelComponents.add(ioLabel);


        registerSizeSelector = new JSlider(16, 100, registerTableSize);
        registerSizeSelector.setToolTipText("Select Table Size");
        registerSizeSelector.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Integer value = ((JSlider)e.getSource()).getValue();
                        registerSizeSpinner.setValue(value);
                        registerTableSize = value;
                    }
                }
        );
        SpinnerModel registerSpinnerModel = new SpinnerNumberModel(registerTableSize, 0, 100, 1);
        registerSizeSpinner = new JSpinner(registerSpinnerModel);
        registerSizeSpinner.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Object value = ((JSpinner)e.getSource()).getValue();
                        registerSizeSelector.setValue(((Integer)value).intValue());
                        registerTableSize = (int) value;
                    }
                }
        );

        textSizeSelector = new JSlider(16, 100, textTableSize);
        textSizeSelector.setToolTipText("Select Table Size");
        textSizeSelector.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Integer value = ((JSlider)e.getSource()).getValue();
                        textSizeSpinner.setValue(value);
                        textTableSize = value;
                    }
                }
        );
        textSizeSpinner = new JSpinner(new SpinnerNumberModel(textTableSize, 0, 100, 1));
        textSizeSpinner.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Object value = ((JSpinner)e.getSource()).getValue();
                        textSizeSelector.setValue(((Integer)value).intValue());
                        textTableSize = (int) value;
                    }
                }
        );
        dataSizeSelector = new JSlider(16, 100, dataTableSize);
        dataSizeSelector.setToolTipText("Select Table Size");
        dataSizeSelector.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Integer value = ((JSlider)e.getSource()).getValue();
                        dataSizeSpinner.setValue(value);
                        dataTableSize = value;
                    }
                }
        );
        dataSizeSpinner = new JSpinner(new SpinnerNumberModel(dataTableSize, 0, 100, 1));
        dataSizeSpinner.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Object value = ((JSpinner)e.getSource()).getValue();
                        dataSizeSelector.setValue(((Integer)value).intValue());
                        dataTableSize = (int) value;
                    }
                }
        );
        IOFontSizeSelector = new JSlider(6, 100, settings.getFontByPosition(Settings.IO_PANE_FONT).getSize());
        IOFontSizeSelector.setToolTipText("Select Font Size");
        IOFontSizeSelector.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Integer value = ((JSlider)e.getSource()).getValue();
                        IOFontSizeSpinner.setValue(value);
                        IOFontSize = value;
                    }
                }
        );
        IOFontSizeSpinner = new JSpinner(new SpinnerNumberModel(IOFontSize, 0, 100, 1));
        IOFontSizeSpinner.addChangeListener(
                new ChangeListener() {
                    @Override
                    public void stateChanged(ChangeEvent e) {
                        Object value = ((JSpinner)e.getSource()).getValue();
                        IOFontSizeSelector.setValue(((Integer)value).intValue());
                        IOFontSize = (int) value;
                    }
                }
        );
        sliderComponents.add(registerSizeSelector);
        spinnerComponents.add(registerSizeSpinner);
        sliderComponents.add(textSizeSelector);
        spinnerComponents.add(textSizeSpinner);
        sliderComponents.add(dataSizeSelector);
        spinnerComponents.add(dataSizeSpinner);
        sliderComponents.add(IOFontSizeSelector);
        spinnerComponents.add(IOFontSizeSpinner);

        Box controlPanel = Box.createHorizontalBox();
        JButton okButton = new JButton("Apply and Close");
        okButton.setToolTipText(CLOSE_TOOL_TIP_TEXT);
        okButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        setWindowSettings();
                        closeDialog();
                    }
                });
        JButton applyButton = new JButton("Apply");
        applyButton.setToolTipText(APPLY_TOOL_TIP_TEXT);
        applyButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        setWindowSettings();
                    }
                });
        JButton resetButton = new JButton("Reset");
        resetButton.setToolTipText(RESET_TOOL_TIP_TEXT);
        resetButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        resetWindowSettings();
                    }
                });
        JButton cancelButton = new JButton("Cancel");
        cancelButton.setToolTipText(CANCEL_TOOL_TIP_TEXT);
        cancelButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        closeDialog();
                    }
                });


        controlPanel.add(Box.createHorizontalGlue());
        controlPanel.add(okButton);
        controlPanel.add(Box.createHorizontalGlue());
        controlPanel.add(applyButton);
        controlPanel.add(Box.createHorizontalGlue());
        controlPanel.add(cancelButton);
        controlPanel.add(Box.createHorizontalGlue());
        controlPanel.add(resetButton);
        controlPanel.add(Box.createHorizontalGlue());

        JPanel tables = new JPanel();
        tables.add(labelComponents);
        tables.add(sliderComponents);
        tables.add(spinnerComponents);

        contents.add(tables, BorderLayout.CENTER);
        contents.add(controlPanel, BorderLayout.SOUTH);

        return contents;
    }

    /**
     * sets each setting's to their current row size then refreshes each window.
     */
    private void setWindowSettings() {
        Settings settings = Globals.getSettings();
        ExecutePane executePane = Globals.getGui().getMainPane().getExecutePane();
        RegistersWindow.setTableSize(registerTableSize);
        Coprocessor0Window.setTableSize(registerTableSize);
        Coprocessor1Window.setTableSize(registerTableSize);
        TextSegmentWindow.setTableSize(textTableSize);
        DataSegmentWindow.setTableSize(dataTableSize);

        Font current = settings.getFontByPosition(Settings.IO_PANE_FONT);
        Font newFont = new Font(current.getFontName(), current.getStyle(), IOFontSize);
        settings.setFontByPosition(Settings.IO_PANE_FONT, newFont);
        SwingUtilities.invokeLater(() -> {
            executePane.getRegistersWindow().refresh();
            mainUI.getMessagesPane().refresh();
            if (executePane.getTextSegmentWindow().getContentPane().getComponentCount() > 0) {
                executePane.getTextSegmentWindow().refresh();
                executePane.getDataSegmentWindow().refresh();
            }
        });

    }

    /**
     * sets each row height back to the default of 16
     */
    private void resetWindowSettings() {
        Settings settings = Globals.getSettings();
        textTableSize = defaultTableSize;
        dataTableSize = defaultTableSize;
        registerTableSize = defaultTableSize;
        IOFontSize = 12; //default font size
        registerSizeSelector.setValue(defaultTableSize);
        textSizeSelector.setValue(defaultTableSize);
        dataSizeSelector.setValue(defaultTableSize);
        IOFontSizeSelector.setValue(IOFontSize);
        registerSizeSpinner.setValue(defaultTableSize);
        textSizeSpinner.setValue(defaultTableSize);
        dataSizeSpinner.setValue(defaultTableSize);
        IOFontSizeSpinner.setValue(IOFontSize);
        RegistersWindow.setTableSize(registerTableSize);
        Coprocessor0Window.setTableSize(registerTableSize);
        Coprocessor1Window.setTableSize(registerTableSize);
        TextSegmentWindow.setTableSize(textTableSize);
        DataSegmentWindow.setTableSize(dataTableSize);
        Font current = settings.getFontByPosition(Settings.IO_PANE_FONT);
        Font newFont = new Font(current.getFontName(), current.getStyle(), IOFontSize);
        settings.setFontByPosition(Settings.IO_PANE_FONT, newFont);
        SwingUtilities.invokeLater(() -> {
            mainUI.getMessagesPane().refresh();
        });

    }

    /**
     * closes the window
     */
    private void closeDialog() {
        tableSizeDialog.setVisible(false);
        tableSizeDialog.dispose();
    }

}
