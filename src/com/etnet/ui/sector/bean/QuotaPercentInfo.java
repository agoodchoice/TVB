package com.etnet.ui.sector.bean;

public class QuotaPercentInfo {
    Long total = null;
    Long balance = null;
    double precent = 0.0;

    public void setTotal(Long total) {
        this.total = total;
        calculate();
    }

    public double getPrecent() {
        return precent;
    }

    public void setBalance(Long balance) {
        this.balance = balance;
        calculate();
    }

    private void calculate() {
        if (this.total != null && this.balance != null && this.total > 0){
            this.precent = (double) this.balance / this.total;
        }else{
        	precent = 0.0;
        }
    }

    public Long getTotal() {
        return total;
    }

    public Long getBalance() {
        return balance;
    }
}
