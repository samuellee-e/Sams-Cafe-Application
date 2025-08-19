package sam.util

import scalikejdbc.*
import sam.model.{User, Meal, Order}

trait Database:
  val derbyDriverClassname = "org.apache.derby.jdbc.EmbeddedDriver"
  val dbURL = "jdbc:derby:samsCafeDB;create=true;"

  Class.forName(derbyDriverClassname)
  ConnectionPool.singleton(dbURL, "me", "mine")
  given AutoSession = AutoSession

object Database extends Database:
  def setupDB(): Unit =
    if (!hasUserTable) UserTable.initialize()
    if (!hasMealTable) MealTable.initialize()
    if (!hasOrderTable) OrderTable.initialize()
    if (!hasOrderItemsTable) OrderItemsTable.initialize()
    if (!hasBMITable) BMITable.initialize()
    if (!hasAdminTable) AdminTable.initialize()

  private def hasUserTable: Boolean =
    DB getTable "users" match
      case Some(_) => true
      case None => false

  private def hasMealTable: Boolean =
    DB getTable "meals" match
      case Some(_) => true
      case None => false

  private def hasOrderTable: Boolean =
    DB getTable "orders" match
      case Some(_) => true
      case None => false

  private def hasOrderItemsTable: Boolean =
    DB getTable "order_items" match
      case Some(_) => true
      case None => false

  private def hasBMITable: Boolean =
    DB getTable "bmi_records" match
      case Some(_) => true
      case None => false

  private def hasAdminTable: Boolean =
    DB getTable "admins" match
      case Some(_) => true
      case None => false

object UserTable extends Database:
  def initialize(): Unit =
    DB autoCommit { implicit session =>
      sql"""
      create table users (
        id int not null GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
        email varchar(255) not null unique,
        password varchar(255) not null,
        name varchar(255) not null,
        age int not null,
        height double,
        weight double,
        dietaryPreferences varchar(500),
        allergens varchar(500),
        mealPreferences varchar(500),
        registrationDate varchar(64),
        lastLogin varchar(64),
        isActive boolean default true
      )
      """.execute.apply()
    }

  def insertSampleData(): Unit =
    val sampleUsers = List(
      ("sam@gmail.com", "123456", "Samuel Lee", 21, 170.0, 65.0, "Vegetarian", "Nuts", "High Protein", java.time.LocalDateTime.now().toString, "", true),
    )

    DB autoCommit { implicit session =>
      sampleUsers.foreach { case (email, password, name, age, height, weight, dietary, allergens, mealPrefs, regDate, lastLogin, isActive) =>
        sql"""
        insert into users (email, password, name, age, height, weight, dietaryPreferences, allergens, mealPreferences, registrationDate, lastLogin, isActive)
        values (${email}, ${password}, ${name}, ${age}, ${height}, ${weight}, ${dietary}, ${allergens}, ${mealPrefs}, ${regDate}, ${lastLogin}, ${isActive})
        """.update.apply()
      }
    }

object MealTable extends Database:
  def initialize(): Unit =
    DB autoCommit { implicit session =>
      sql"""
      create table meals (
        id varchar(50) not null primary key,
        name varchar(255) not null,
        price double not null,
        description varchar(1000),
        imagePath varchar(500),
        calories int not null,
        protein int not null,
        fat int not null,
        carbs int not null,
        ingredients varchar(1000),
        tags varchar(500),
        allergens varchar(500),
        portionSize varchar(100),
        isActive boolean default true,
        createdDate varchar(64),
        bmiRecommendation varchar(50)
      )
      """.execute.apply()
    }

  def insertSampleData(): Unit =
    val sampleMeals = List(
      ("M7281946503721", "Grilled Chicken Salad", 18.50, "Fresh mixed greens with grilled chicken",
        "/images/chicken_salad.jpg", 450, 35, 12, 25, "Chicken,Mixed Greens,Tomatoes,Olive Oil",
        "High Protein,Gluten-Free", "None", "250g", true, java.time.LocalDateTime.now().toString, "normal,underweight"),
      ("M7281946506688", "Vegetarian Buddha Bowl", 16.00, "Quinoa bowl with roasted vegetables",
        "/images/buddha_bowl.jpg", 520, 18, 22, 65, "Quinoa,Sweet Potato,Broccoli,Avocado,Tahini",
        "Vegetarian,Vegan,Gluten-Free", "Sesame", "300g", true, java.time.LocalDateTime.now().toString, "all"),
      ("M7281780803721", "Beef Burger Deluxe", 22.00, "Grass-fed beef patty with lettuce, tomato",
        "/images/beef_burger.jpg", 680, 32, 38, 45, "Beef Patty,Brioche Bun,Cheddar Cheese",
        "High Protein", "Dairy,Gluten", "350g", true, java.time.LocalDateTime.now().toString, "underweight"),
      ("M7235676503721", "Salmon Teriyaki", 24.50, "Pan-seared salmon with teriyaki glaze",
        "/images/teriyaki_salmon.jpg", 590, 42, 18, 35, "Salmon Fillet,Jasmine Rice,Broccoli,Carrots",
        "High Protein,Gluten-Free", "Fish,Soy", "320g", true, java.time.LocalDateTime.now().toString, "normal,overweight"),
      ("M7298566503721", "Light Garden Salad", 12.00, "Mixed greens with cucumber, cherry",
        "/images/garden_salad.jpg", 180, 8, 4, 15, "Mixed Greens,Cucumber,Cherry",
        "Low Calorie,Vegetarian,Vegan,Gluten-Free", "None", "200g", true, java.time.LocalDateTime.now().toString, "overweight,obese"),
      ("M7298566511091", "Vegan Pasta Primavera", 19.00, "Whole wheat pasta with seasonal vegetable",
        "/images/vegan_pasta.jpg", 480, 16, 8, 78, "Whole Wheat Pasta,Zucchini,Bell Peppers",
        "Vegan,Vegetarian", "Gluten", "320g", true, java.time.LocalDateTime.now().toString, "all"),
      ("M7298576783721", "Turkey Avocado Wrap", 17.50, "Lean turkey breast, avocado, and spinach",
        "/images/turkey_wrap.jpg", 420, 28, 14, 38, "Turkey Breast,Avocado,Spinach, and Hummus",
        "High Protein", "Gluten,Sesame", "280g", true, java.time.LocalDateTime.now().toString, "normal,underweight"),
      ("M7347866503721", "Lentil Soup Bowl", 14.00, "Hearty lentil soup with carrots, and celery",
        "/images/lentil_soup.jpg", 360, 20, 6, 55, "Lentils,Carrots,Celery,Onion,Bread",
        "Vegan,Vegetarian", "Gluten", "300g", true, java.time.LocalDateTime.now().toString, "all"),
      ("M7291111503721", "Shrimp Stir-Fry", 23.00, "Stir-fried shrimp with mixed vegetables",
        "/images/shrimp_stirfry.jpg", 540, 38, 15, 48, "Shrimp,Broccoli,Bell Peppers,Carrots",
        "High Protein,Gluten-Free", "Shellfish", "330g", true, java.time.LocalDateTime.now().toString, "normal,overweight"),
      ("M7298092303721", "Greek Yogurt Parfait", 11.00, "Layers of Greek yogurt and fresh berries",
        "/images/yogurt_parfait.jpg", 290, 14, 6, 42, "Greek Yogurt,Blueberries,Granola,Honey",
        "Vegetarian", "Dairy,Gluten", "200g", true, java.time.LocalDateTime.now().toString, "underweight,normal")
    )


    DB autoCommit { implicit session =>
      sampleMeals.foreach { case (id, name, price, desc, imagePath, calories, protein, fat, carbs, ingredients, tags, allergens, portion, isActive, createdDate, bmiRec) =>
        sql"""
        insert into meals (id, name, price, description, imagePath, calories, protein, fat, carbs, ingredients, tags, allergens, portionSize, isActive, createdDate, bmiRecommendation)
        values (${id}, ${name}, ${price}, ${desc}, ${imagePath}, ${calories}, ${protein}, ${fat}, ${carbs}, ${ingredients}, ${tags}, ${allergens}, ${portion}, ${isActive}, ${createdDate}, ${bmiRec})
        """.update.apply()
      }
    }

object BMITable extends Database:
  def initialize(): Unit =
    DB autoCommit { implicit session =>
      sql"""
      create table bmi_records (
        id int not null GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
        userId int not null,
        height double not null,
        weight double not null,
        bmi double not null,
        category varchar(50) not null,
        recordDate varchar(64) not null,
        notes varchar(500)
      )
      """.execute.apply()
    }

object AdminTable extends Database:
  def initialize(): Unit =
    DB autoCommit { implicit session =>
      sql"""
      create table admins (
        id int not null GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
        email varchar(255) not null unique,
        password varchar(255) not null,
        name varchar(255) not null,
        role varchar(50) default 'admin',
        isActive boolean default true,
        createdDate varchar(64)
      )
      """.execute.apply()
    }

    // Insert default admin
    sql"""
    insert into admins (email, password, name, role, isActive, createdDate)
    values ('admin@samscafe.com', 'admin123', 'Super Admin', 'super_admin', true, ${java.time.LocalDateTime.now().toString})
    """.update.apply()

object OrderTable extends Database:
  def initialize(): Unit =
    DB autoCommit { implicit session =>
      sql"""
      create table orders (
        id varchar(50) not null primary key,
        userId int not null,
        tableNumber varchar(50),
        totalPrice double not null,
        totalCalories int not null,
        totalProtein int not null,
        totalFat int not null,
        totalCarbs int not null,
        status varchar(50) not null,
        orderDate varchar(64) not null,
        completedDate varchar(64),
        notes varchar(500)
      )
      """.execute.apply()
    }

object OrderItemsTable extends Database:
  def initialize(): Unit =
    DB autoCommit { implicit session =>
      sql"""
      create table order_items (
        id int not null GENERATED ALWAYS AS IDENTITY (START WITH 1, INCREMENT BY 1),
        orderId varchar(50) not null,
        mealId varchar(50) not null,
        quantity int not null,
        unitPrice double not null,
        totalPrice double not null,
        FOREIGN KEY (orderId) REFERENCES orders(id),
        FOREIGN KEY (mealId) REFERENCES meals(id)
      )
      """.execute.apply()
    }