package com.example.quickcash.unittests;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.example.quickcash.controllers.DashboardController;
import com.example.quickcash.models.UserModel;
import com.example.quickcash.utils.constants.InputConstants;
import com.example.quickcash.utils.constants.TestConstants;
import com.example.quickcash.utils.firebase.AuthManager;
import com.example.quickcash.utils.validation.DashboardValidation;

import org.junit.Before;
import org.junit.Test;

public class DashboardUnitTests {
    private DashboardValidation validator;
    private AuthManager mockAuthManager;
    private UserModel employeeUser;
    private UserModel employerUser;

    private String email = TestConstants.ValidUser.EMAIL;
    private String password = TestConstants.ValidUser.PASSWORD;
    private String name = TestConstants.ValidUser.NAME;
    private String phoneNumber = TestConstants.ValidUser.PHONE_NUMBER;
    private String employee = TestConstants.ValidUser.ROLE_EMPLOYEE;
    private String employer = TestConstants.ValidUser.ROLE_EMPLOYER;

    @Before
    public void setup () {
        validator = new DashboardValidation();
        mockAuthManager = mock(AuthManager.class);

        employeeUser = new UserModel();
        employerUser = new UserModel();

        employeeUser.setUserModel(email, password, name, phoneNumber, employee);
        employerUser.setUserModel(email, password, name, phoneNumber, employer);
    }

    @Test
    public void checkLoggedIn() {
        when(mockAuthManager.isUserLoggedIn()).thenReturn(true);
        assertTrue(validator.isLoggedIn(mockAuthManager));

        when(mockAuthManager.isUserLoggedIn()).thenReturn(false);
        assertFalse(validator.isLoggedIn(mockAuthManager));
    }

    @Test
    public void checkForUserRole() {
        assertEquals(InputConstants.ROLE_TYPES.get(2), validator.isUserType(employeeUser));
        assertEquals(InputConstants.ROLE_TYPES.get(1), validator.isUserType(employerUser));
        assertNotEquals(InputConstants.ROLE_TYPES.get(1), validator.isUserType(employeeUser));
        assertNotEquals(InputConstants.ROLE_TYPES.get(2), validator.isUserType(employerUser));
    }

    @Test
    public void calculateTotalIncomeForEmployee() {
        DashboardController controller = new DashboardController(mockAuthManager);

        double totalIncome = controller.getTotalIncome();

        assertTrue("Total income should be non-negative", totalIncome >= 0);
    }

    @Test
    public void formatIncomeDisplay() {

        DashboardController controller = new DashboardController(mockAuthManager);

        String formatted = controller.formatIncome(1234.56);
        assertEquals("$1,234.56", formatted);
        assertEquals("$0.00", controller.formatIncome(0.0));
        assertEquals("$1.50", controller.formatIncome(1.5));
    }

    @Test
    public void employeeRoleCanViewIncome() {
        assertTrue("Employee should be able to view income",
                validator.canViewTotalIncome(employeeUser));

        assertFalse("Employer should not view total income",
                validator.canViewTotalIncome(employerUser));
    }

}
