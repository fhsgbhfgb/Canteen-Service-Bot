Title of the project: Interactive Canteen Service Bot
 
 Programming language used: Java
 
 API Used: TelegramBots API
 
 The Interactive Service Bot helps in placing order for canteen products in a remote way.
 Eliminates the need for physically going to the counter and waiting for order to be prepared.
 Gives us the menu of the canteen and helps in placing order for our food items.
 Based on the food items, ordered, tells the preparatory time required for the user's order
 along with the total cost/bill that the user has incurred.
 
 Data Structure Used:-
 1. Hash Map: Used for storing the items ordered along with their quantity.
 2. Concurrent Hash Map: Used for keeping track of the active orders.

To run the project,
1. Add the Telegram Bot Username and Token ID in Main.class
2. Install maven and run the command in the home directory of the project: mvn clean install
3. In the same directory, run the next command: mvn exec:java -Dexec.mainClass="com.canteen.Main"
