package com.mycompany.myappserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelDuplexHandler;

public class MyStreamHandler extends ChannelDuplexHandler {

  private static Logger logger = LoggerFactory.getLogger(MyStreamHandler.class);

  private Router router;

  public MyStreamHandler(Router router) {

    router = router;

  }

}

