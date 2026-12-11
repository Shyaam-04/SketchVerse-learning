public class Merchant {
    private int merchantId;
    private String merchantName;
    private double commissionRate;

    public Merchant(int merchantId)
    {
        this.merchantId = merchantId;
    }

    public int getMerchantId()
    {
        return this.merchantId;
    }

    public String getMerchantName()
    {
        return this.merchantName;
    }
    public double getCommissionRate()
    {
        return this.commissionRate;
    }
    public void setMerchantName(String name)
    {
        this.merchantName = name;
    }
    public boolean setCommissionRate(double rate)
    {
        if(rate<0 || rate>100)
        {
            System.out.println("Enter valid commission %");
            return false;
        }
        this.commissionRate = rate;
        return true;
    }

    @Override 
    public String toString()
    {
        return "Merchant ID: " + merchantId +
           "\nMerchant Name: " + merchantName +
           "\nCommission Rate: " + commissionRate + "%";
    }

    
}
