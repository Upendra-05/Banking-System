package banking;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.Scanner;

public class BankingApp 
{
	public static void main(String[] args)
	{
		Scanner sc = new Scanner(System.in);
		Connection con = null;
		try
		{
			Class.forName("oracle.jdbc.driver.OracleDriver");
			con = DriverManager.getConnection("jdbc:oracle:thin:@localhost:1521:XE","system","1405");
			while(true)
			{
				System.out.println("\n====WELCOME TO BANKING APPLICATION====");
				System.out.println("1. Register (Account created)");
				System.out.println("2. Login");
				System.out.println("3. Exit");
				System.out.println("Enter your choice :");
				int choice = sc.nextInt();
				
				if(choice==1)
				{
					System.out.println("Enter the Account number :");
					int acNo = sc.nextInt();
					System.out.println("Enter the Username :");
					String name = sc.next();
					System.out.println("Create the Password :");
					String password = sc.next();
					System.out.println("Adding the Amount :");
					double balance = sc.nextDouble();
					
					PreparedStatement ps = con.prepareStatement("insert into accounts values(?,?,?,?)");
					
					ps.setInt(1, acNo);
					ps.setString(2, name);
					ps.setString(3, password);
					ps.setDouble(4, balance);
					
					int rows = ps.executeUpdate();
					if(rows>0)
					{
						System.out.println("Account created Successfully!!!");
					}
					else
					{
						System.out.println("Registration Failed!!!");
					}
					ps.close();
				}
				else if(choice==2)
				{
					System.out.println("Enter the Account number :");
					int acNo = sc.nextInt();
					System.out.println("Enter the password :");
					String password = sc.next();
					
					PreparedStatement ps = con.prepareStatement("select * from accounts where ac_no=? AND password=?");
					
					ps.setInt(1, acNo);
					ps.setString(2, password);
					
					ResultSet rs = ps.executeQuery();
					if(rs.next())
					{
						System.out.println("Login Successfully! Welcome"+rs.getString("holder_name")+"!!");
						
						boolean loggedIn = true;
						while(loggedIn)
						{
							System.out.println("\n===ACCOUNT MENU===");
							System.out.println("1. Deposit ");
							System.out.println("2. Withdraw ");
							System.out.println("3. Check Balance ");
							System.out.println("4. Logout ");
							System.out.println("Choose Option :");
							int option = sc.nextInt();
							
							if(option==1)
							{
								System.out.println("Enter the deposit amount :");
								double amount = sc.nextDouble();
								
								PreparedStatement psDep = con.prepareStatement("update accounts set balance=balance+ ? where ac_no=?");
								psDep.setDouble(1,amount);
								psDep.setInt(2, acNo);
								
								int updated = psDep.executeUpdate();
								if(updated>0)
									System.out.println("Deposit Successfully!!");
								psDep.close();
							}
							else if(option==2)
							{
								System.out.println("Enter the Withdraw amount :");
								double amount = sc.nextDouble();
								
								PreparedStatement psBal = con.prepareStatement("select balance from accounts where ac_no=?");
								psBal.setInt(1, acNo);
								ResultSet rsBal = psBal.executeQuery();
								while(rsBal.next())
								{
									double current = rsBal.getDouble(1);
									if(current>=amount)
									{
										PreparedStatement psWith = con.prepareStatement("update accounts set balance=balance- ? where ac_no=?");
										psWith.setDouble(1, amount);
										psWith.setInt(2, acNo);
										psWith.executeUpdate();
										System.out.println("Withdraw Successfull!!");
										psWith.close();
									}
									else
									{
										System.out.println("Insufficient Balance!!");
									}
								}
								rsBal.close();
								psBal.close();
							}
							else if(option==3)
							{
								PreparedStatement psCheck = con.prepareStatement("select holder_name,balance from accounts where ac_no=?");
								psCheck.setInt(1, acNo);
								ResultSet rsCheck = psCheck.executeQuery();
								if(rsCheck.next())
								{
									System.out.println("Account Holder :"+rsCheck.getString(1));
									System.out.println("Account Balance :"+rsCheck.getDouble(2));
								}
								rsCheck.close();
								psCheck.close();
							}
							else if(option==4)
							{
								System.out.println("Logout Successfully!!");
								loggedIn=false;
							}
							else
							{
								System.out.println("Invalid Option!!");
							}
						}
					}
					else
					{
						System.out.println("Invalid Account Number or Password!!!");
					}
				}
				else if(choice==3)
				{
					 System.out.println("Thank you for visiting our bank!");
	                 sc.close();
	                 con.close();
	                 return;
				}
				else 
				{
                    System.out.println("Invalid choice! Try again");
                }
			}
		}
		catch(Exception e)
		{
			System.out.println("Error !!"+e.getMessage());
		}
	}
}
