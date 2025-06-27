# IS25-AM37

## Professors and Tutors
- Alessandro Margara (In charge Professor)
-  Dario D’Abate (Teaching assistant and lab Supervisor)
-  Gian Enrico Conti (Lab Supervisor)
-  Giovanni Arriciati (lab Tutor)
-  Filippo Balzarini (lab Tutor)
-  Matteo Figini (lab Tutor)
-  Luca Song (lab Tutor)
-  Francesco Tarantino (lab Tutor)

## Group Members          
- Cristiano Corona
- Hamas Dar
- Lorenzo D'Auria
- Mattia Ermasi

## Project Overview
Software Engineering project 2025  
This project is a Java-based implementation of the table game **Galaxy Trucker** developed at Politecnico di Milano

## Instructions
This game works in a LAN connection between the devices. We suggest connecting to the same wi-fi network or use hotspot.
To play the game browse to the "app" folder containing tha jar in terminal and type:
- Server ->  java -jar target/app-1.0-SNAPSHOT.jar server <rmi_port> <socket_port>
- Client ->  java -jar target/app-1.0-SNAPSHOT.jar client <rmi/socket> <server_ip> <rmi_port/socket_port> <tui/gui>

*note: to get the server_ip run on the machine this commands:
- Linux -> ip addr
- Windows -> ipconfig 

### Development Tools
**IDE**: IntelliJ IDEA <br>
**PMS**: Maven <br>
**TES**: JUnit <br>

### Status

| Functionality    | State                                      | Notes                                                                    |
|------------------|--------------------------------------------|--------------------------------------------------------------------------|
| BaseRules        |  <span style="color:yellow">100%</span>🟢| Last bit of testing missing                                                |
| CompleteRules    |  <span style="color:green">95%</span> 🟢 | Last bit of testing missing                                                |
| Controller       |  <span style="color:orange">95%</span>🟢 | Finishing testing                                                          |
| CLI / TUI        |  <span style="color:green">95%</span> 🟢 | Working cards logic, need to finsh other phases                            |
| GUI              |  <span style="color:green">80%</span>  🟡|                                                                            |
| Save-State       |  <span style="color:green">0%</span>  🔴 |                                                                            |
| First Flight Mode|  <span style="color:green">100%</span> 🟢 | Completed implementation in the model, finishing testing                   |
| RMI              |  <span style="color:red">100%</span>   🟢 | Working pardigm, need to push through (finishing last phases of the game   |
| Socket           |  <span style="color:red">95%</span>   🟢 | Working pardigm, need to push through (finishing last phases of the game   |
