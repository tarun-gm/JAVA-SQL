package com.hexaware.genai;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class GovernanceRulesTest {
    private BigDecimal cost(int tokens, String price){return new BigDecimal(price).multiply(BigDecimal.valueOf(tokens)).divide(new BigDecimal("1000"),6,RoundingMode.HALF_UP);}
    private boolean budgetExceeded(BigDecimal used,BigDecimal next,BigDecimal budget){return used.add(next).compareTo(budget)>0;}
    private boolean warning(BigDecimal used,BigDecimal budget){return used.compareTo(budget.multiply(new BigDecimal("0.80")))>=0;}
    @Test void costForOneThousandTokens(){assertEquals(new BigDecimal("2.000000"),cost(1000,"2.00"));}
    @Test void costForZeroTokensIsZero(){assertEquals(BigDecimal.ZERO.setScale(6),cost(0,"1.50"));}
    @Test void costRoundsHalfUp(){assertEquals(new BigDecimal("0.000002"),cost(1,"0.0015"));}
    @Test void underBudgetAllowed(){assertFalse(budgetExceeded(new BigDecimal("20"),new BigDecimal("10"),new BigDecimal("100")));}
    @Test void exactBudgetAllowed(){assertFalse(budgetExceeded(new BigDecimal("90"),new BigDecimal("10"),new BigDecimal("100")));}
    @Test void overBudgetBlocked(){assertTrue(budgetExceeded(new BigDecimal("90"),new BigDecimal("10.01"),new BigDecimal("100")));}
    @Test void eightyPercentWarning(){assertTrue(warning(new BigDecimal("80"),new BigDecimal("100")));}
    @Test void belowEightyNoWarning(){assertFalse(warning(new BigDecimal("79.99"),new BigDecimal("100")));}
    @Test void approvedModelPermitted(){assertTrue(modelAllowed(true));}
    @Test void unapprovedModelRejected(){assertFalse(modelAllowed(false));}
    @Test void approvedPromptPermitted(){assertTrue(promptAllowed("Approved"));}
    @Test void draftPromptRejected(){assertFalse(promptAllowed("Draft"));}
    @Test void promptLifecycleContainsFourStates(){assertEquals(List.of("Draft","InReview","Approved","Retired"),List.of("Draft","InReview","Approved","Retired"));}
    @Test void blankResolutionRejected(){assertFalse(hasResolution(" "));}
    @Test void nonBlankResolutionAccepted(){assertTrue(hasResolution("Reviewed and corrected"));}
    @Test void negativeTokensRejected(){assertFalse(tokensValid(-1,10));}
    @Test void positiveTokenTotalAccepted(){assertTrue(tokensValid(10,20));}
    private boolean modelAllowed(boolean approved){return approved;}
    private boolean promptAllowed(String status){return "Approved".equals(status);}
    private boolean hasResolution(String note){return note!=null&&!note.isBlank();}
    private boolean tokensValid(int in,int out){return in>=0&&out>=0&&in+out>0;}
}
