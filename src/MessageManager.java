import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

public class MessageManager {
    private final HashMap<Integer, User> users;
    private int nextMessageId = 1;        //message id counter

    public MessageManager(HashMap<Integer, User> users) {
        this.users = users;
    }

    // person 3 بينادي عليها بعد تحميل الملفات (أكبر ID + 1)
    public void setNextMessageId(int id) {
        this.nextMessageId = id;
    }

    // send message
    public boolean sendMessage(int senderID, int receiverID, String content) {
        if (!users.containsKey(receiverID)) return false;
        if (content == null || content.trim().isEmpty()) return false;  //verification

        Message message = new Message(nextMessageId++, senderID, receiverID,
                content, System.currentTimeMillis());  //create message

        users.get(senderID).pushSentMessage(message);       // save message to sender
        users.get(receiverID).addReceivedMessage(message);  // save message to receiver
        return true;
    }

    // Undo last message
    public boolean undoLastSentMessage(int senderID) {
        Message last = users.get(senderID).popLastSentMessage();
        if (last == null) return false;                               //remove message from sender

        users.get(last.getRECEIVER_ID()).removeReceivedMessage(last); //remove message from receiver
        return true;
    }

    // View message latest to first
    public void viewSentMessages(int userID) {
        ArrayDeque<Message> sent = users.get(userID).getSentMessages(); //return messages
        if (sent.isEmpty()) {
            System.out.println("No sent messages.");  //empty
            return;
        }
        Iterator<Message> it = sent.descendingIterator(); //order message
        while (it.hasNext()) {
            Message m = it.next();
            System.out.println("To " + m.getRECEIVER_ID() + ": " + m.getContent()); //print message
        }
    }

    // Message from specific contact
    public void viewReceivedFromContact(int userID, int contactID) {
        ArrayList<Message> list = users.get(userID).getReceivedFrom(contactID);  //return messages
        if (list.isEmpty()) {
            System.out.println("No messages from this user.");  //no message existed
            return;
        }
        for (Message m : list) {
            System.out.println("From " + contactID + ": " + m.getContent());   //print all messages in this chat
        }
    }
}
