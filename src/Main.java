import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.locks.LockSupport;

public class Main {

    static class Trava {
        private final AtomicBoolean ocupado = new AtomicBoolean(false);

        public void lock() {
            while (!ocupado.compareAndSet(false, true)) { // enquanto 1 ta sendo executado o 2 fica tentando executar, porem ela recebe o inverso, e fica tentando entrar, assim que o 1 liberar o 2 passa de false para true e executa tb
                Thread.onSpinWait();
            }
        }

        public void unlock() {
            ocupado.set(false);
        }
    }

    public static void main(String[] args) {
        Trava lock = new Trava();

        Runnable t = () -> {
            lock.lock();
            try {
                System.out.println(Thread.currentThread().getName() + " - começou");
                LockSupport.parkNanos(TimeUnit.SECONDS.toNanos(1));
            } finally {
                System.out.println(Thread.currentThread().getName() + " - acabou");
                lock.unlock();
            }
        };

        Thread t1 = new Thread(t, "Thread1");
        Thread t2 = new Thread(t, "Thread2");

        t1.start();
        t2.start();
    }
}