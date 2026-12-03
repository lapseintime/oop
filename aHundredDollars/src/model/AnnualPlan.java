package model;

/** INHERITANCE + POLYMORPHISM: the Annual membership plan. */
public class AnnualPlan extends MembershipPlan {

    @Override public String getCode()        { return "ANNUAL"; }
    @Override public String getDisplayName() { return "Annual"; }
    @Override public int getDurationDays()   { return 365; }
    @Override public String getDurationText(){ return "12 months"; }
    @Override public String getDescription() { return "Best value for long-term members"; }
}
