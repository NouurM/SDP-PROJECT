import java.util.HashMap;
import java.util.Map;

public class MembersAggregate implements Aggregate {
    private final Map<String, Member> members;

    public MembersAggregate() {
        this.members = new HashMap<>();
    }

    @Override
    public Iterator createIterator() {
        return new MemberIterator(members);
    }

    public void insertMember(Member member) {
        // need getMemberId() getter on Member 
        members.put(member.getMemberId(), member);
    }

    public Member getMember(String memberId) {
        return members.get(memberId);
    }

    public boolean memberExists(String id) {
        return members.containsKey(id);
    }
}
