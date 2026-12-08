import java.util.*;

public class Main {

    public static void main(String args[]) {
        Scanner sc = new Scanner(System.in);
        ArrayList<Merchant> merchants = new ArrayList<>();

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
                    boolean duplicate = false;
                    int merchantId;
                    try {
                        merchantId = sc.nextInt();
                    } catch(InputMismatchException e)
                    {
                        System.out.println("Enter an Integer!");
                        sc.nextLine(); //consumes invlaid input
                        break;
                    }
                    
                    for (Merchant merchant : merchants) {
                        if (merchant.getMerchantId() == merchantId) {
                            System.out.println("Duplicate merchant ID!");
                            duplicate = true;
                            break;
                        }
                    }
                    if (duplicate) {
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

                    merchants.add(merchant);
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
                    for (Merchant merchant : merchants) {
                        System.out.println(merchant);
                    }
                    System.out.println();
                }

                // searching merchant by id
                case 3 -> {
                    System.out.println("Enter merchant id: ");
                    boolean found = false;
                    try {
                        int id = sc.nextInt();
                        sc.nextLine();
                        for (Merchant merchant : merchants) {
                            int merchantId = merchant.getMerchantId();
                            if (merchantId == id) {
                                System.out.println(merchant);
                                found = true;
                                break;
                            }
                        }
                        if (!found) {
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
                        boolean found = false;
                        for (Merchant merchant : merchants) {
                            if (merchant.getMerchantId() == id) {
                                found = true;
                                System.out.print("Enter new commission rate in %: ");
                                double rate = sc.nextDouble();
                                boolean commission_success = merchant.setCommissionRate(rate);
                                if (commission_success) {
                                    System.out.println("Merchant commission rate updated successfully!");
                                    break;
                                } else {
                                    System.out.println("Wrong commission rate value!");
                                }
                            }
                        }
                        if (!found) {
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
                        boolean found = false;

                        //using enhanced for loop, might cause exception
                        for (int i = 0; i < merchants.size(); i++) {
                            if (merchants.get(i).getMerchantId() == id) {
                                merchants.remove(i);
                                found = true;
                                System.out.println("Removed merchant successfully!");
                                break;
                            }
                        }
                        if (!found) {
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
