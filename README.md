# JavaFX Online Voting System

A modern, secure online voting platform built with JavaFX and H2 database.

## Features

### Admin Dashboard
- **Candidate Management**: Add and view candidates with party affiliations
- **Voter Management**: Register new voters and monitor voting status
- **Real-time Results**: View live election results and vote counts

### Voter Dashboard
- **Secure Voting**: Cast votes for registered candidates
- **Vote Verification**: Prevent multiple voting attempts
- **Results Viewing**: Access election results and charts

### Technical Features
- **H2 Database**: Embedded database for data persistence
- **Modern UI**: Clean, responsive JavaFX interface
- **Security**: Role-based access control
- **Data Integrity**: Transaction-safe voting process

## Requirements

- Java 17 or higher
- Maven 3.6 or higher
- JavaFX 19

## Quick Start

1. **Run the Application**:
   ```bash
   run.bat
   ```

2. **Default Login Credentials**:
   - **Admin**: username: `admin`, password: `admin123`
   - **Voters**: Create through admin panel

## Project Structure

```
src/
├── main/
│   ├── java/com/voting/
│   │   ├── VotingApp.java          # Main application class
│   │   ├── controller/             # JavaFX controllers
│   │   ├── model/                  # Data models
│   │   ├── database/               # Database operations
│   │   └── util/                   # Utility classes
│   └── resources/
│       ├── fxml/                   # JavaFX FXML files
│       └── css/                    # Stylesheets
```

## Database Schema

### Users Table
- `id` (Primary Key)
- `username` (Unique)
- `password`
- `role` (ADMIN/VOTER)
- `full_name`
- `has_voted` (Boolean)

### Candidates Table
- `id` (Primary Key)
- `name`
- `party`
- `description`
- `vote_count`

## Usage Guide

### For Administrators
1. Login with admin credentials
2. **Manage Candidates**: Add candidates with party information
3. **Manage Voters**: Register new voters with credentials
4. **Monitor Results**: View real-time voting results

### For Voters
1. Login with voter credentials (created by admin)
2. **View Candidates**: Browse candidate information
3. **Cast Vote**: Select and confirm your vote
4. **View Results**: Check election results after voting

## Security Features

- **Authentication**: Username/password verification
- **Authorization**: Role-based access control
- **Vote Integrity**: One vote per user enforcement
- **Data Security**: Transaction-safe database operations

## Development

### Build Commands
```bash
# Compile
mvn clean compile

# Run
mvn javafx:run

# Package
mvn clean package
```

### Database Location
- Database files are stored in `./data/` directory
- Automatic initialization on first run
- Persistent data across application restarts

## Troubleshooting

1. **JavaFX Module Issues**: Ensure JavaFX is properly installed
2. **Database Errors**: Check write permissions in project directory
3. **Maven Issues**: Verify Maven installation and JAVA_HOME

## License

This project is for educational purposes.