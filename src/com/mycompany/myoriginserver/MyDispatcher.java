package com.mycompany.myoriginserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelDuplexHandler;

public class MyDispatcher extends ChannelDuplexHandler implements Dispatcher {

  private static Logger logger = LoggerFactory.getLogger(MyDispatcher.class);

  private Router router;

  public MyDispatcher(Router router) {

    router = router;

  }

}

