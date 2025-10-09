# Sam's Cafe - Premium Dining Experience

A modern cafe management system built with Scala and ScalaFX, featuring customer ordering, nutrition tracking, and administrative controls.

## Demo Video

[![Sam's Cafe Demo](https://img.youtube.com/vi/rEaj_jwLmyY/maxresdefault.jpg)](https://www.youtube.com/watch?v=rEaj_jwLmyY)

*Click the image above to watch the demo video*

## Features

### Customer Features
- **User Authentication**: Secure registration and login system
- **Food Catalog**: Browse available meals with detailed information
- **Shopping Cart**: Add meals, adjust quantities, and manage orders
- **Order Management**: Place orders with table numbers and track order status
- **Customer Profile**: View and manage personal information
- **BMI Tracker**: Monitor body mass index and health metrics
- **Nutrition Statistics**: Track nutritional intake from orders

### Admin Features
- **Admin Dashboard**: Centralized control panel for cafe management
- **Order Management**: View and update order statuses
- **Menu Management**: Add, edit, and remove meals from the catalog
- **User Management**: View customer information and activity

## Technology Stack

- **Language**: Scala 3
- **UI Framework**: ScalaFX (JavaFX wrapper)
- **Database**: SQLite (via Slick or JDBC)
- **Build Tool**: SBT 
- **Architecture**: MVC Pattern with FXML views

## Prerequisites

- **JDK**: Java 11 or higher
- **Scala**: 3.x
- **SBT**: 1.x or higher
- **JavaFX**: 17 or higher

## Installation

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd sams-cafe
   ```

2. **Install dependencies**
   ```bash
   sbt update
   ```

3. **Run the application**
   ```bash
   sbt run
   ```

## Database Setup

The application automatically initializes the database on first run:
- Creates necessary tables (Users, Meals, Orders, etc.)
- Inserts sample data if tables are empty
- Uses SQLite for local data storage

## Usage

### For Customers

1. **Getting Started**
   - Launch the application
   - Register a new account or login with existing credentials
   - Browse the food catalog

2. **Placing Orders**
   - Select meals from the catalog
   - View meal details including nutrition information
   - Add items to cart with desired quantities
   - Proceed to checkout and specify table number
   - Receive order confirmation

3. **Health Tracking**
   - Access BMI Tracker to monitor health metrics
   - View Nutrition Statistics for dietary insights
   - Update profile information as needed

### For Administrators

1. **Access Admin Panel**
   - Select "Admin Login" from welcome screen
   - Enter admin credentials
   - Access the admin dashboard

2. **Manage Operations**
   - Monitor incoming orders and update statuses
   - Add or modify menu items
   - View customer analytics
   - Manage system settings

## Configuration

Database and application settings can be configured in:
- `Database.scala` - Database connection and initialization
- `application.conf` - General application settings (if applicable)

## Data Models

### User
- Email, password (encrypted), name
- Age, height, weight (for BMI tracking)
- Last login timestamp

### Meal
- Name, description, price
- Category (e.g., Main Course, Beverage, Dessert)
- Nutritional information (calories, protein, carbs, etc.)
- Availability status

### Order
- Unique order ID
- Associated user and items
- Table number
- Timestamp and status
- Total price calculation

## Sample Data

On first run, the application inserts sample data:
- Default admin account
- Sample menu items
- Demo customer accounts (optional)

## Troubleshooting

### Database Issues
- Delete the SQLite database file to reset
- Check file permissions for database directory

### UI Not Displaying
- Verify JavaFX is properly installed
- Check FXML file paths in resources
- Ensure CSS styles are loading correctly

### Build Errors
- Run `sbt clean` followed by `sbt compile`
- Verify Scala and SBT versions match requirements
- Check dependency versions in `build.sbt`

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Learning Outcomes

This project demonstrates practical application of object-oriented programming concepts in Scala:

* **Inheritance**: Abstract `Account` class extended by `User` and `Admin` entities with shared and specialized properties
* **Polymorphism**: Method overriding in `save()` implementations and uniform handling through `Database` trait
* **Abstraction**: Abstract classes defining common interfaces while allowing specialized concrete implementations
* **Generic Programming**: Type-safe collections using `ObservableBuffer[T]`, `Option[T]`, and `Try[T]` for robust error handling
* **MVC Architecture**: Clear separation between models, views, and controllers for maintainable codebase
* **Database Integration**: ScalikeJDBC with Derby for persistent storage and transaction management
* **State Management**: Centralized application state using singleton pattern and observable collections
* **Type Safety**: Leveraging Scala's strong type system with ScalaFX property types for reactive UI binding

The challenges faced during development, particularly with database integration, controller communication, and Scala-JavaFX interoperability, provided valuable experience in software architecture and object-oriented design patterns.

## Credits
**Developer**: Samuel Lee Zhi Jian  
**Institution**: Sunway University  
**Course**: Object-Oriented Programming     
**Academic Session**: April/2025

### Special Thanks:
* Dr. Chin Teck Min for guidance and support
* Scala and ScalaFX communities for excellent documentation and resources
* SQLite team for robust database engine
* Fellow students and testers for feedback

This project was developed as part of an Object-Oriented Programming course, showcasing the practical application of Scala in building real-world desktop applications.

---

**Version**: 1.0.0  
**Last Updated**: October 2025  
**Status**: Active Development
