package model;

/** INHERITANCE + POLYMORPHISM: the 2-Weeks membership plan. */
public class TwoWeekPlan extends MembershipPlan {

    @Override public String getCode()        { return "2-WEEKS"; }
    @Override public String getDisplayName() { return "2-Weeks"; }
    @Override public int getDurationDays()   { return 14; }
    @Override public String getDurationText(){ return "14 days"; }
    @Override public String getDescription() { return "Short pass to try the gym"; }
}
