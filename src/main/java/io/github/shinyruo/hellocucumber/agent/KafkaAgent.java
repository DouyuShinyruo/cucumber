package io.github.shinyruo.hellocucumber.agent;

import lombok.extern.log4j.Log4j2;
import org.apache.kafka.clients.consumer.*;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.Producer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

@Log4j2
public class KafkaAgent extends AbstractAgent implements MessagingAgent {

    private final String topic;
    private final Producer<String, String> producer;
    private final Consumer<String, String> consumer;

    private ConsumerRecords<String, String> consumerRecord;

    private final Long DEFAULT_POLL_DURATION = 1000L;

    public KafkaAgent(String agentName, Properties properties) {
        super(agentName, properties);
        this.topic = properties.getProperty("topic");
        this.producer = new KafkaProducer<>(setUpProducerConfig(properties));
        this.consumer = new KafkaConsumer<>(setUpConsumerConfig(properties));
    }

    private Properties setUpProducerConfig(Properties properties) {
        final Properties producerProperties = new Properties();
        producerProperties.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, properties.getProperty("bootstrap.servers"));
        producerProperties.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        producerProperties.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class.getName());
        return producerProperties;
    }

    private Properties setUpConsumerConfig(Properties properties) {
        final Properties consumerProperties = new Properties();
        consumerProperties.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, properties.getProperty("bootstrap.servers"));
        consumerProperties.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class.getName());
        consumerProperties.put(ConsumerConfig.GROUP_ID_CONFIG, properties.getProperty("group.id"));
        consumerProperties.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        return consumerProperties;
    }

    public void subscribe(String... topics) {
        consumer.subscribe(List.of(topics));
    }

    @Override
    public void sendMessage(String message) {
        try {
            producer.send(new ProducerRecord<>(topic, message));
        } catch (Exception e) {
            log.error("Error sending message to Kafka topic: {}", topic, e);
        }
    }

    @Override
    public String receiveMessage() {
        this.consumerRecord = consumer.poll(Duration.ofMillis(DEFAULT_POLL_DURATION));
        var iterator = consumerRecord.iterator();
        if (!iterator.hasNext()) {
            return null;
        }
        return iterator.next().value();
    }

    @Override
    public List<String> receiveMessages() {
        this.consumerRecord = consumer.poll(Duration.ofMillis(DEFAULT_POLL_DURATION));
        List<ConsumerRecord<String, String>> recordsList = new ArrayList<>();
        consumerRecord.records(topic).forEach(recordsList::add);
        return recordsList.stream().map(ConsumerRecord::value).toList();
    }

    @Override
    public void cleanup() {
        try {
            if (consumer != null) {
                consumer.unsubscribe();
                consumer.close(Duration.ofSeconds(5));
                log.info("Kafka consumer closed for agent: {}", getAgentName());
            }
        } catch (Exception e) {
            log.error("Error closing Kafka consumer for agent: {}", getAgentName(), e);
        }
        try {
            if (producer != null) {
                producer.flush();
                producer.close();
                log.info("Kafka producer closed for agent: {}", getAgentName());
            }
        } catch (Exception e) {
            log.error("Error closing Kafka producer for agent: {}", getAgentName(), e);
        }
    }
}
