/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/UnitTests/JUnit4TestClass.java to edit this template
 */
package minicalc;

import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 *
 * @author info
 */
public class MiniCalcTest {
    private static MiniCalc gui;
    
    public MiniCalcTest() {
    }
    
    @BeforeClass
    public static void setUpClass() {
    }
    
    @AfterClass
    public static void tearDownClass() {
    }
    
    @Before
    public void setUp() {
        MiniCalc.main(null);
        while ((gui = MiniCalc.gui)  == null) {
            Thread.yield();
        }
        
        while (!MiniCalc.initDone) {
            Thread.yield();
        }
    }
    
    @After
    public void tearDown() {
        gui.setVisible(false);
        gui.dispose();
    }

    @Test
    public void test20CalcButtonPlus() {
        System.out.println("minicalc.MiniCalcTest.test20CalcButtonPlus()");
        gui.inputField1.setText("1");
        gui.inputField2.setText("2");
        gui.calculateButton.doClick();
        
        assertEquals("3.0", gui.outputField.getText());
        
        gui.inputField1.setText("1.2");
        gui.inputField2.setText("3.4");
        gui.operationChooser.setSelectedItem("+");
        gui.calculateButton.doClick();
        
        assertEquals("4.6", gui.outputField.getText());
    }
    
    @Test
    public void test60CalcInputField1ReturnFocusTransfer() {
        System.out.println("minicalc.MiniCalcTest.test60CalcInputField1ReturnFocusTransfer()");
        gui.inputField1.setText("1");
        gui.inputField1.postActionEvent();
        
        assertTrue(gui.inputField2.isFocusOwner());
    }
}
