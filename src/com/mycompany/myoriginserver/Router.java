package com.mycompany.myoriginserver;

import java.nio.file.Path;

import io.netty.channel.ChannelHandler;

public interface Router {

  void buildRouterTable();

  ChannelHandler newHandlerInstance(Path path) throws Exception;

  ChannelHandler route(String path);

}

