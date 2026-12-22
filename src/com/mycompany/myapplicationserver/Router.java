package com.mycompany.myapplicationserver;

import java.nio.file.Path;

import io.netty.channel.ChannelHandler;

public interface Router {

  void buildRouterTable(Path pubDir);

  ChannelHandler newHandlerInstance(Path path) throws Exception;

  ChannelHandler route(String path);

}

