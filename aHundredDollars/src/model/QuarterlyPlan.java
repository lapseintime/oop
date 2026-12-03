package model;

/** INHERITANCE + POLYMORPHISM: the Quarterly membership plan. */
public class QuarterlyPlan extends MembershipPlan {

    @Override public String getCode()        { return "QUARTERLY"; }
    @Override public String getDisplayName() { return "Quarterly"; }
    @Override public int getDurationDays()   { return 90; }
    @Override public String getDurationText(){ return "3 months"; }
    @Override public String getDescription() { return "A steady commitment, billed every 3 months"; }
}
