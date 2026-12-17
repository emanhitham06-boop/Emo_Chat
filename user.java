public class user {
    private String username;
    private String password;
    private MySet<user> outEdges;
    private MySet<user> inEdges;

    public user(String username, String password) {
        this.username = username;
        this.password = password;
        this.outEdges = new MyHashSet<>();
        this.inEdges = new MyHashSet<>();
    }

    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public MySet<user> getOutEdges() { return outEdges; }
    public MySet<user> getInEdges() { return inEdges; }

    public MySet<user> getFriends() {
        MySet<user> friends = new MyHashSet<>();
        for (user u : outEdges) {
            if (inEdges.contains(u)) friends.add(u);
        }
        return friends;
    }

    public MySet<user> getPendingRequests() {
        MySet<user> pending = new MyHashSet<>();
        for (user u : outEdges) {
            if (!inEdges.contains(u)) pending.add(u);
        }
        return pending;
    }

    public MySet<user> getIncomingRequests() {
        MySet<user> incoming = new MyHashSet<>();
        for (user u : inEdges) {
            if (!outEdges.contains(u)) incoming.add(u);
        }
        return incoming;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof user)) return false;
        user other = (user) obj;
        return this.username.equals(other.username);
    }

    @Override
    public int hashCode() {
        return username.hashCode();
    }

    @Override
    public String toString() {
        return username;
    }
}