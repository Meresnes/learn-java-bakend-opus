package course.ch22;

import com.hazelcast.config.Config;
import com.hazelcast.core.*;
import org.apache.activemq.ActiveMQConnectionFactory;
import org.apache.activemq.broker.BrokerService;
import javax.jms.*;
import java.util.UUID;

/** Один локальный узел и брокер в процессе приложения. */
public final class LocalBus implements AutoCloseable {
    private final BrokerService broker = new BrokerService();
    public final HazelcastInstance node;
    public final Connection connection;

    public LocalBus() throws Exception {
        String name = "course-" + UUID.randomUUID();
        broker.setBrokerName(name);
        broker.setPersistent(false);
        broker.setUseJmx(false);
        broker.setUseShutdownHook(false);
        broker.start();
        connection = new ActiveMQConnectionFactory("vm://" + name + "?create=false").createConnection();
        connection.start();
        Config config = new Config().setClusterName(name);
        config.setProperty("hazelcast.operation.thread.count", "2");
        config.setProperty("hazelcast.operation.generic.thread.count", "2");
        var network = config.getNetworkConfig();
        network.getInterfaces().setEnabled(true).addInterface("127.0.0.1");
        network.getJoin().getAutoDetectionConfig().setEnabled(false);
        network.getJoin().getMulticastConfig().setEnabled(false);
        node = Hazelcast.newHazelcastInstance(config);
    }

    public Session session() throws JMSException {
        return connection.createSession(true, Session.SESSION_TRANSACTED);
    }

    public void close() throws Exception {
        try { connection.close(); }
        finally {
            node.shutdown();
            broker.stop();
        }
    }
}
