package mars.venus;

import mars.Globals;
import mars.Settings;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;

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
 * Action class for the Settings menu item to control whether data should be polluted or not.
 */
public class SettingsDataPolluterAction extends GuiAction{
    JDialog dataPolluterDialog;

    JButton dataPolluteButton;
    JButton dataUnpolluteButton;
    JCheckBox dataPolluteOnLoad;
    JButton registerPolluteButton;
    JButton registerUnpolluteButton;
    JCheckBox registerPolluteOnLoad;
    boolean dataRandomize;
    boolean registerRandomize;
    /**
     *  Create a new SettingsDataPolluterAction.  Has all the GuiAction parameters.
     */
    public SettingsDataPolluterAction(String name, Icon icon, String descrip,
                                           Integer mnemonic, KeyStroke accel, VenusUI gui) {
        super(name, icon, descrip, mnemonic, accel, gui);
    }

    /**
     *  When this action is triggered, launch a dialog to view and modify
     *  table settings.
     */
    public void actionPerformed(ActionEvent e) {
        dataPolluterDialog = new JDialog(Globals.getGui(), "Data Polluter", true);
        dataPolluterDialog.setContentPane(buildDialogPanel());
        dataPolluterDialog.setDefaultCloseOperation(
                JDialog.DO_NOTHING_ON_CLOSE);
        dataPolluterDialog.addWindowListener(
                new WindowAdapter() {
                    public void windowClosing(WindowEvent we) {
                        closeDialog();
                    }
                });
        dataPolluterDialog.pack();
        dataPolluterDialog.setLocationRelativeTo(Globals.getGui());
        dataPolluterDialog.setVisible(true);
    }
    private JPanel buildDialogPanel() {
        JPanel contents = new JPanel(new BorderLayout(20, 20));
        Settings settings = Globals.getSettings();
        dataRandomize = settings.getBooleanSetting(Settings.DATA_SEGMENT_DATA_POLLUTION);
        registerRandomize = settings.getBooleanSetting(Settings.REGISTER_AND_COPROCESSOR_DATA_POLLUTION);
        contents.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel labelComponents = new JPanel(new GridLayout(2, 1));
        JPanel buttonComponents = new JPanel(new GridLayout(2, 3));

        JLabel dataLabel = new JLabel("Data Segment Pollution: ");
        labelComponents.add(dataLabel);
        JLabel registerLabel = new JLabel("Register Pollution: ");
        labelComponents.add(registerLabel);

        JPanel instructions = new JPanel(new FlowLayout(FlowLayout.CENTER));
        // create deaf, dumb and blind checkbox, for illustration
        JCheckBox illustrate =
                new JCheckBox() {
                    protected void processMouseEvent(MouseEvent e) {  }
                    protected void processKeyEvent(KeyEvent e) {  }
                };
        illustrate.setSelected(true);
        instructions.add(illustrate);
        instructions.add(new JLabel("= to save pollution settings"));

        dataPolluteButton = new JButton("Pollute Data");
        dataUnpolluteButton = new JButton("Unpollute Data");
        dataPolluteOnLoad = new JCheckBox();
        registerPolluteButton = new JButton("Pollute Registers");
        registerUnpolluteButton = new JButton("Unpollute Registers");
        registerPolluteOnLoad = new JCheckBox();
        dataPolluteButton.setPreferredSize(registerPolluteButton.getPreferredSize());
        dataUnpolluteButton.setPreferredSize(registerUnpolluteButton.getPreferredSize());
        dataPolluteButton.setEnabled(!dataRandomize);
        dataUnpolluteButton.setEnabled(dataRandomize);
        dataPolluteOnLoad.setSelected(settings.getBooleanSetting(Settings.DATA_SEGMENT_DATA_POLLUTION_SAVING));
        registerPolluteButton.setEnabled(!registerRandomize);
        registerUnpolluteButton.setEnabled(registerRandomize);
        registerPolluteOnLoad.setSelected(settings.getBooleanSetting(Settings.REGISTER_AND_COPROCESSOR_POLLUTION_SAVING));

        dataPolluteButton.setToolTipText("Use to pollute the Data Segment table");
        dataUnpolluteButton.setToolTipText("Use to unpollute the Data Segment table");
        dataPolluteOnLoad.setToolTipText("Check this to save pollution settings");
        registerPolluteButton.setToolTipText("Use to pollute the Data Segment table");
        registerUnpolluteButton.setToolTipText("Use to unpollute the Data Segment table");
        registerPolluteOnLoad.setToolTipText("Check this to save pollution settings");

        dataPolluteButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dataUnpolluteButton.setEnabled(true);
                        dataPolluteButton.setEnabled(false);
                    }
                }
        );
        dataUnpolluteButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        dataUnpolluteButton.setEnabled(false);
                        dataPolluteButton.setEnabled(true);
                    }
                }
        );
        dataPolluteOnLoad.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {

                    }
                }
        );
        registerPolluteButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        registerUnpolluteButton.setEnabled(true);
                        registerPolluteButton.setEnabled(false);
                    }
                }
        );
        registerUnpolluteButton.addActionListener(
                new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        registerUnpolluteButton.setEnabled(false);
                        registerPolluteButton.setEnabled(true);
                    }
                }
        );

        JPanel dataPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        dataPanel.add(dataPolluteButton);
        dataPanel.add(dataUnpolluteButton);
        dataPanel.add(dataPolluteOnLoad);
        JPanel registerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        registerPanel.add(registerPolluteButton);
        registerPanel.add(registerUnpolluteButton);
        registerPanel.add(registerPolluteOnLoad);


        Box controlPanel = Box.createHorizontalBox();
        JButton okButton = new JButton("Apply and Close");
        okButton.setToolTipText(CLOSE_TOOL_TIP_TEXT);
        okButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        setDataPollutionSettings();
                        closeDialog();
                    }
                });
        JButton applyButton = new JButton("Apply");
        applyButton.setToolTipText(APPLY_TOOL_TIP_TEXT);
        applyButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        setDataPollutionSettings();
                    }
                });
        JButton resetButton = new JButton("Reset");
        resetButton.setToolTipText(RESET_TOOL_TIP_TEXT);
        resetButton.addActionListener(
                new ActionListener() {
                    public void actionPerformed(ActionEvent e) {
                        resetSettings();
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


        JPanel gridPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10); // spacing around components
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gridPanel.add(dataPolluteButton, gbc);
        gbc.gridx = 1; gridPanel.add(dataUnpolluteButton, gbc);
        gbc.gridx = 2; gridPanel.add(dataPolluteOnLoad, gbc);
        gbc.gridy = 1; // move to next row
        gbc.gridx = 0; gridPanel.add(registerPolluteButton, gbc);
        gbc.gridx = 1; gridPanel.add(registerUnpolluteButton, gbc);
        gbc.gridx = 2; gridPanel.add(registerPolluteOnLoad, gbc);

        contents.add(instructions, BorderLayout.NORTH);
        contents.add(gridPanel, BorderLayout.CENTER);
        contents.add(controlPanel, BorderLayout.SOUTH);
        return contents;
    }
    /**
     * sets each setting's to their current pollution setting then refreshes each window.
     */
    public void setDataPollutionSettings(){
        ExecutePane executePane = Globals.getGui().getMainPane().getExecutePane();
        Settings settings = Globals.getSettings();
        boolean dataPollute = !dataPolluteButton.isEnabled();
        boolean registerPollute = !registerPolluteButton.isEnabled();

        if (executePane.getTextSegmentWindow().getContentPane().getComponentCount() > 0){
            if (dataPollute) {
                Globals.memory.repollutMemory();
            } else {
                Globals.memory.unpollutMemory();
            }
            executePane.getDataSegmentWindow().updateValues();
            executePane.getDataSegmentWindow().refresh();
        }
        RegistersPane registersPane = Globals.getGui().getRegistersPane();
        if (registerPollute) {
            registersPane.getRegistersWindow().repollutRegisters();
            registersPane.getCoprocessor1Window().repollutRegisters();
        } else {
            registersPane.getRegistersWindow().unpollutRegisters();
            registersPane.getCoprocessor1Window().unpollutRegisters();
        }

        // Always save checkbox states
        settings.setBooleanSetting(Settings.DATA_SEGMENT_DATA_POLLUTION_SAVING, dataPolluteOnLoad.isSelected());
        settings.setBooleanSetting(Settings.REGISTER_AND_COPROCESSOR_POLLUTION_SAVING, registerPolluteOnLoad.isSelected());

        // Save pollution state if checkbox is checked
        if (dataPolluteOnLoad.isSelected()) {
            settings.setBooleanSetting(Settings.DATA_SEGMENT_DATA_POLLUTION, dataPollute);
        }
        if (registerPolluteOnLoad.isSelected()) {
            settings.setBooleanSetting(Settings.REGISTER_AND_COPROCESSOR_DATA_POLLUTION, registerPollute);
        }

        // Apply runtime state last, AFTER persistent save
        settings.setBooleanSettingNonPersistent(Settings.DATA_SEGMENT_DATA_POLLUTION, dataPollute);
        settings.setBooleanSettingNonPersistent(Settings.REGISTER_AND_COPROCESSOR_DATA_POLLUTION, registerPollute);
    }

    /**
     * sets each button back to its original state, pollute buttons true, unpollute false and persistent false
     */
    public void resetSettings(){
        Settings settings = Globals.getSettings();

        settings.setBooleanSetting(Settings.DATA_SEGMENT_DATA_POLLUTION, false);
        settings.setBooleanSetting(Settings.DATA_SEGMENT_DATA_POLLUTION_SAVING, false);
        settings.setBooleanSetting(Settings.REGISTER_AND_COPROCESSOR_DATA_POLLUTION, false);
        settings.setBooleanSetting(Settings.REGISTER_AND_COPROCESSOR_POLLUTION_SAVING, false);

        dataPolluteButton.setEnabled(true);
        dataUnpolluteButton.setEnabled(false);
        dataPolluteOnLoad.setSelected(false);
        registerPolluteButton.setEnabled(true);
        registerUnpolluteButton.setEnabled(false);
        registerPolluteOnLoad.setSelected(false);

        ExecutePane executePane = Globals.getGui().getMainPane().getExecutePane();
        if (executePane.getTextSegmentWindow().getContentPane().getComponentCount() > 0){
            Globals.memory.unpollutMemory();
            executePane.getDataSegmentWindow().updateValues();
            executePane.getDataSegmentWindow().refresh();
        }
    }
    /**
     * closes the window
     */
    private void closeDialog() {
        dataPolluterDialog.setVisible(false);
        dataPolluterDialog.dispose();
    }
}
