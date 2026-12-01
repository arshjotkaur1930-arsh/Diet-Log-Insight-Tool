<<<<<<< HEAD
# Diet Log Insight Tool

A Java-based console application for managing food records, tracking meals, and monitoring daily and weekly nutritional intake.

## Project Information

- **Project Name:** Diet Log Insight Tool
- **Project Code:** JAVA-P014
- **Language:** Java
- **Database:** MySQL
- **Database Connectivity:** JDBC
- **IDE:** Eclipse

## Features

- Create and manage user profiles.
- Add and view food items.
- Record meals with quantity and meal type.
- Automatically calculate calories, protein, carbohydrates, and fats.
- View meal history.
- Generate daily nutrition reports.
- Generate weekly nutrition reports.
- Store application data in MySQL.

## Technologies Used

- Java
- Object-Oriented Programming
- JDBC
- MySQL
- MySQL Connector/J
- JUnit
- Eclipse IDE
- MySQL Workbench

## Project Structure

```text
Diet_log_Insight_Tool/
├── src/
│   └── com.dietlog/
│       ├── model/
│       ├── repository/
│       ├── service/
│       └── util/
├── test/
├── data/
├── Documentation/
├── .project
├── .classpath
├── .gitignore
└── README.md
```

## Database Design

The application uses three main database tables:

1. **users** – Stores user profiles and nutritional targets.
2. **foods** – Stores food items and their nutritional values.
3. **meals** – Stores meal records and connects users with food items.

Foreign keys maintain relationships between the tables.

## Nutrition Calculation

Nutritional values are calculated using:

`Nutrient Value = (Nutrient per 100g × Quantity in grams) / 100`

## Setup Instructions

1. Install Java JDK.
2. Install MySQL Server.
3. Create a database named `diet_log_db`.
4. Configure the required database tables.
5. Add MySQL Connector/J to the Java project.
6. Set the following Windows environment variables:

   - `DB_USER`
   - `DB_PASSWORD`

7. Open the project in Eclipse.
8. Run `Main.java`.

## Testing

JUnit is used to test application functionality, service operations, repository operations, and input validation.

JDBC integration tests are also used to verify database operations.

## Documentation

The complete project documentation is available in the `Documentation` folder.

## Future Enhancements

- Graphical user interface.
- Nutrition charts and dashboards.
- Food database API integration.
- PDF report generation.
- User authentication.
- Mobile application support.

## Author

**Arshjot Kaur**

B.E. Computer Science and Engineering (AI & ML)  
Chitkara University, Punjab

**Project Code:** JAVA-P014
=======
# Diet-Log-Insight-Tool
Java-based Diet and Nutrition Management System using JDBC and MySQL
>>>>>>> refs/remotes/origin/main
