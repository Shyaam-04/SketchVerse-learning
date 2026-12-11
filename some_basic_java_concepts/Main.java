import java.util.*;

public class Main {

    public static void main(String args[]) {
        Scanner sc = new Scanner(System.in);
        HashMap<Integer, Merchant> merchants = new HashMap<>();

        System.out.println();
        System.out.println();
        System.out.println("********************");
        System.out.println("MERCHANT MANAGEMENT SYSTEM");
        System.out.println("********************");
        System.out.println();
        System.out.println();

        int ch = 0;
        while (ch != 7) {
            System.out.println("Enter choice: ");
            System.out.println("1. Add merchant");
            System.out.println("2. View all merchants");
            System.out.println("3. Search merchant by id");
            System.out.println("4. Update Commission Rate");
            System.out.println("5. Remove Merchant");
            System.out.println("6. Display Total Merchants");
            System.out.println("7. Exit");
            System.out.print("your choice: ");
            try {
                ch = sc.nextInt();
            } catch(InputMismatchException e)
            {
                System.out.println("Enter a number between 1 to 7!");
                sc.nextLine();
                continue;
            }
            
            sc.nextLine();
            System.out.println();

            switch (ch) {
                // adding merchant
                case 1 -> {
                    System.out.print("Enter merchant ID: ");
                    int merchantId;
                    try {
                        merchantId = sc.nextInt();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter an Integer!");
                        sc.nextLine(); //consumes invlaid input
                        break;
                    }
                    
                    if(merchants.containsKey(merchantId))
                    {
                        System.out.println("Merchant already exists!");
                        break;
                    }
                    

                    sc.nextLine();
                    System.out.print("Enter merchant name: ");
                    String merchantName;
                    try {
                        merchantName = sc.nextLine();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter a valid string for merchant name!");
                        break;
                    }
                    System.out.print("Enter commission rate in (%): ");
                    double commissionRate;
                    try {
                        commissionRate = sc.nextDouble();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter a valid value");
                        sc.nextLine();
                        break;
                    }

                    Merchant merchant = new Merchant(merchantId);
                    merchant.setMerchantName(merchantName);
                    boolean commission_check = merchant.setCommissionRate(commissionRate);
                    if (!commission_check)
                        break;

                    merchants.put(merchantId, merchant);
                    System.out.println("Merchant added successfully");
                    System.out.println();
                }
                // viewing all merchants
                case 2 -> {
                    if (merchants.size() == 0) {
                        System.out.println("No merchants present!");
                        break;
                    }
                    System.out.println("All merchants present: ");
                    for(Integer merchantId: merchants.keySet())
                    {
                        System.out.println(merchants.get(merchantId));
                        System.out.println();
                    }
                    System.out.println();
                }

                // searching merchant by id
                case 3 -> {
                    System.out.println("Enter merchant id: ");
                    try {
                        int id = sc.nextInt();
                        sc.nextLine();
                        if(merchants.containsKey(id))
                        {
                            Merchant merchant = merchants.get(id);
                            System.out.println(merchant);
                        }
                        else
                        {
                            System.out.println("Merchant not found!");
                        }
                        System.out.println();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter valid Merchant ID as an integer!");
                        sc.nextLine();
                    }
                }

                // updating commission rate
                case 4 -> {
                    System.out.print("Enter merchant id that you want to change commission rate for: ");
                    try {
                        int id = sc.nextInt();
                        if(merchants.containsKey(id))
                        {
                            Merchant merchant = merchants.get(id);
                            System.out.print("Enter new commission rate: ");
                            double rate = sc.nextDouble();
                            boolean correct = merchant.setCommissionRate(rate);
                            if(correct)
                                System.out.println("Commission rate updated succesfully!");
                                
                        }
                        else
                        {
                            System.out.println("Merchant not found!");
                        }

                        System.out.println();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter correct values!");
                        sc.nextLine();
                    }
                    
                }

                // Removing merchant based on ID
                case 5 -> {
                    System.out.print("Enter merchant id that you want to remove: ");
                    try {
                        int id = sc.nextInt();
                        sc.nextLine();

                        //using enhanced for loop, might cause exception
                        if(merchants.containsKey(id))
                        {
                            merchants.remove(id);
                            System.out.println("Merchant removed successfully!");
                        }
                        else
                        {
                            System.out.println("Merchant not found!");
                        }
                        System.out.println();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter proper value for merchant ID");
                        sc.nextLine();
                    }
                    
                }

                //Displaying total number of merchants
                case 6 -> {
                    System.out.println("total number of merchants present in system: "+merchants.size());
                    System.out.println();
                }

                // exit condition
                case 7 -> {
                    System.out.println("Exitting\n");
                }
                default -> {
                    System.out.println("Invalid choice. Choose option between 1 and 7");
                }
            }
        }

        sc.close();
    }

}
