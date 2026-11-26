package observer;

import message.Message;

public interface MessageListener {
    void onMessage(Message msg);
}

