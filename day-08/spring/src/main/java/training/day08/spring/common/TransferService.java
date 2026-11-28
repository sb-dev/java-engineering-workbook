package training.day08.spring.common;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Supplied in-memory request registry. This service does not move money. */
public final class TransferService {
    public record Command(String fromAccount, String toAccount, long amountMinor) {}
    public record Transfer(String transferId, String fromAccount, String toAccount, long amountMinor) {}
    public record Submission(Transfer transfer, boolean replay) {}
    public static final class KeyConflictException extends RuntimeException {
        public KeyConflictException() { super("Idempotency key was used with different parameters"); }
    }
    private record Saved(Command command, Transfer transfer) {}
    private final Map<String,Saved> saved = new HashMap<>();
    private long sequence;

    public synchronized Submission submit(String key, Command command) {
        requireText(key,"key");
        if (key.length()>100) throw new IllegalArgumentException("key exceeds 100 characters");
        Objects.requireNonNull(command,"command");
        requireText(command.fromAccount(),"fromAccount"); requireText(command.toAccount(),"toAccount");
        if (command.fromAccount().equals(command.toAccount())) throw new IllegalArgumentException("accounts must differ");
        if (command.amountMinor()<=0) throw new IllegalArgumentException("amountMinor must be positive");
        Saved previous=saved.get(key);
        if (previous!=null) {
            if (!previous.command().equals(command)) throw new KeyConflictException();
            return new Submission(previous.transfer(),true);
        }
        long next=Math.incrementExact(sequence);
        Transfer transfer=new Transfer("tx-"+next,command.fromAccount(),command.toAccount(),command.amountMinor());
        saved.put(key,new Saved(command,transfer)); sequence=next;
        return new Submission(transfer,false);
    }
    private static void requireText(String value,String name) {
        if(value==null || value.isBlank()) throw new IllegalArgumentException(name+" is required");
    }
}
