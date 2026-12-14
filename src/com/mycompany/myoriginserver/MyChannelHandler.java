package com.mycompany.myoriginserver;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelDuplexHandler;

public class MyChannelHandler extends ChannelDuplexHandler {

  private static Logger logger = LoggerFactory.getLogger(MyChannelHandler.class);

  private Router router;

  public MyChannelHandler(Router router) {

    router = router;

  }

}

