import java.util.Map;

public class MemberIterator implements Iterator {
    private final java.util.Iterator<Member> it;

    public MemberIterator(Map<String, Member> members) {
        this.it = members.values().iterator();
    }

    @Override
    public boolean hasNext() {
        return it.hasNext();
    }

    @Override
    public Object Next() {
        return it.next();
    }
}
