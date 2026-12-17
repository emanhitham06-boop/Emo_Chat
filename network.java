import java.util.ArrayList;
import java.util.List;

public class network {
    private MyMap<String, user> users = new MyHashMap<>();
    private user currentUser;

    public void loadFromDatabase(String currentUsername) {
        users = new MyHashMap<>();
        ArrayList<String> allUsers = DatabaseConnection.getAllUsersFromDB();
        for (String uname : allUsers) {
            users.put(uname, new user(uname, ""));
        }

        ArrayList<Object[]> friendships = DatabaseConnection.getAllFriendships();
        for (Object[] row : friendships) {
            String senderName = (String) row[0];
            String receiverName = (String) row[1];
            int state = (int) row[2];

            user s = users.get(senderName);
            user r = users.get(receiverName);
            if (s == null || r == null) continue;

            if (state == 2) {
                s.getOutEdges().add(r);
                r.getInEdges().add(s);
            } else if (state == 1) {
                s.getOutEdges().add(r);
                r.getInEdges().add(s);
                r.getOutEdges().add(s);
                s.getInEdges().add(r);
            }
        }

        this.currentUser = users.get(currentUsername);
    }

    public user getCurrentUser() { return currentUser; }
    public MyMap<String, user> getAllUsers() { return users; }
    public user getUserByUsername(String username) { return users.get(username); }

    public void sendFriendRequest(user sender, user receiver) {
        if (sender == null || receiver == null || sender.equals(receiver)) return;
        sender.getOutEdges().add(receiver);
        receiver.getInEdges().add(sender);
        DatabaseConnection.setFriendshipState(sender.getUsername(), receiver.getUsername(), 2);
    }

    public void acceptFriendRequest(user currentUser, user requester) {
        if (currentUser == null || requester == null) return;
        currentUser.getOutEdges().add(requester);
        requester.getInEdges().add(currentUser);
        DatabaseConnection.setFriendshipState(requester.getUsername(), currentUser.getUsername(), 1);
    }

    public void cancelFriendRequest(user sender, user receiver) {
        if (sender == null || receiver == null) return;
        sender.getOutEdges().remove(receiver);
        receiver.getInEdges().remove(sender);
        DatabaseConnection.setFriendshipState(sender.getUsername(), receiver.getUsername(), 0);
    }

    public void rejectFriendRequest(user currentUser, user requester) {
        if (currentUser == null || requester == null) return;
        requester.getOutEdges().remove(currentUser);
        currentUser.getInEdges().remove(requester);
        DatabaseConnection.setFriendshipState(requester.getUsername(), currentUser.getUsername(), 0);
    }

    public void removeFriend(user currentUser, user friendToRemove) {
        if (currentUser == null || friendToRemove == null) return;
        currentUser.getOutEdges().remove(friendToRemove);
        currentUser.getInEdges().remove(friendToRemove);
        friendToRemove.getOutEdges().remove(currentUser);
        friendToRemove.getInEdges().remove(currentUser);
        DatabaseConnection.removeFriendshipBothWays(currentUser.getUsername(), friendToRemove.getUsername());
    }

    public boolean areFriends(String userA, String userB) {
        user a = users.get(userA);
        user b = users.get(userB);
        if (a == null || b == null) return false;
        return a.getOutEdges().contains(b) && a.getInEdges().contains(b);
    }

    public List<user> getPeopleYouMayKnow(user currentUser) {
        List<user> suggestions = new ArrayList<>();
        if (currentUser == null) return suggestions;

        MySet<user> myFriends = currentUser.getFriends();
        MySet<user> added = new MyHashSet<>();

        for (user friend : myFriends) {
            for (user fof : friend.getFriends()) {
                if (!fof.equals(currentUser)
                        && !myFriends.contains(fof)
                        && !currentUser.getOutEdges().contains(fof)
                        && !currentUser.getInEdges().contains(fof)
                        && !added.contains(fof)) {
                    suggestions.add(fof);
                    added.add(fof);
                }
            }
        }
        return suggestions;
    }
}