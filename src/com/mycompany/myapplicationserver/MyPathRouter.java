package com.mycompany.myapplicationserver;

import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.Files;
import java.nio.file.FileVisitor;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.util.HashMap;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import io.netty.channel.ChannelHandler;

public class MyPathRouter {

  private Logger logger = LoggerFactory.getLogger(MyPathRouter.class);

  private HashMap<Path, ChannelHandler> routerTable;

  public void buildRouterTable(Path appDir) {

    routerTable = new HashMap<Path, ChannelHandler>();

    FileVisitor<Path> fileVisitor = new SimpleFileVisitor<Path>() {

      @Override
      public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {

        Path path2 = appDir.relativize(path);
        Path path3 = Path.of("/").resolve(path2);

        try {

          ChannelHandler channelHandler = newHandlerInstance(path);

          routerTable.put(path3, channelHandler);

          logger.info("Loaded the leaf {} {}", path3, channelHandler);

        } catch (Exception e) {

          logger.warn("Unable to load the leaf {}", path3, e);

        }

        return FileVisitResult.CONTINUE;

      }

    };

    try {

      Files.walkFileTree(appDir, fileVisitor);

      logger.info("Walked the tree {}", appDir);

    } catch (Exception e) {

      logger.warn("Unable to walk the tree {}", appDir, e);

    }

  }

  public ChannelHandler newHandlerInstance(Path path) throws Exception {

    ChannelHandler channelHandler;

    if (path.toString().endsWith(".jar")) {

      URL[] urls = { path.toUri().toURL() };

      ClassLoader classLoader = URLClassLoader.newInstance(urls);

      Class<?> clazz = classLoader.loadClass("MyChannelHandler");

      channelHandler = (ChannelHandler) clazz.getConstructor().newInstance();

    } else {

      channelHandler = new MyFileHandler(path);

    }

    return channelHandler;

  }

  public ChannelHandler route(String path) {

    Path path2 = Path.of(path);
    Path path3 = path2.normalize();

    ChannelHandler channelHandler;

    boolean _isFound;

    if (path.endsWith("/")) {

      _isFound =
        (channelHandler = routerTable.get(path3.resolve("index.html"))) != null ||
        (channelHandler = routerTable.get(path3.resolve("index.jar"))) != null
      ;

    } else {

      _isFound =
        (channelHandler = routerTable.get(path3)) != null ||
        (channelHandler = routerTable.get(Path.of(path3.toString().replaceFirst("\\.[^\\.]+$", "") + ".jar"))) != null ||
        (channelHandler = routerTable.get(path3.resolve("index.html"))) != null ||
        (channelHandler = routerTable.get(path3.resolve("index.jar"))) != null ||
        (channelHandler = routerTable.get(path3.resolveSibling("default.jar"))) != null
      ;

    }

    return channelHandler;

  }

}

