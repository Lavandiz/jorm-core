<h1>Java ORM prototype</h1> <br/>

<h4>Object-Relational Mapping.</h4><br>
 It's a programming technique used to convert data between incompatible type systems – in particular, between object-oriented programming languages and relational databases.<br/>
 Here is a core idea that shows how an ORM works with reflection technologies
<br/><br/>

<h3>Definition of objects</h3>


	public class Customers implements IEntity {  // implementing the IEntity  makes the object eligible for ORM

	public int Id_pm; // _pm prefix is for define Primary Key

	public String customerName_cn; // _cn prefix is for define Column Name

	public String customerPhone_cn;

	public String customerAddress_cn;

	public Sales customerId_cn;// mapping to sales object // sales.customerId_cn = customer.Id_pm

	public Jorm Jorm = new Jorm(this); // ORM registration
	}



<h4>Here is an example</h4><br/>

	Customer myCustomer = new Customer();	//call an instance of customer object
	myCustomer.Jorm.CreateTable(); // Register your object to the ORM container
 	(ORM just create a table called 'customers' if not exists)

	myCustomer.customerName_cn="Kemal"; //set a name
	myCustomer.customerPhone_cn="07556190000"; //set a phone
	myCustomer.customerAddress_cn="London - United Kingdom"; //set an address
	myCustomer.Jorm.Add();  //New customer has been added to the database
