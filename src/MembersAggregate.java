import java.util.LinkedHashMap;
import java.util.Map;

public class MembersAggregate implements Aggregate {
    // LinkedHashMap keeps members in the order they registered.
    private final Map<String, Member> members;

    public MembersAggregate() {
        this.members = new LinkedHashMap<>();
    }

    @Override
    public Iterator createIterator() {
        return new MemberIterator(members);
    }

    public void insertMember(Member member) {
        if (members.containsKey(member.getId())) {
            throw new IllegalStateException("Member already exists.");
        }
        members.put(member.getId(), member);
    }

    public Member getMember(String memberId) {
        return members.get(memberId);
    }

    public boolean memberExists(String id) {
        return members.containsKey(id);
    }
}
