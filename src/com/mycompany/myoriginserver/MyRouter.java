package com.mycompany.myoriginserver;

import java.io.IOException;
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

public class MyRouter implements Router {

  private static Logger logger = LoggerFactory.getLogger(MyRouter.class);

  private Path pubDir;

  private HashMap<Path, ChannelHandler> routerTable = new HashMap<Path, ChannelHandler>();

  public MyRouter(Path pubDir) {

    this.pubDir = pubDir;

  }

  public void buildRouterTable() {

    FileVisitor<Path> fileVisitor = new SimpleFileVisitor<Path>() {

      @Override
      public FileVisitResult visitFile(Path path, BasicFileAttributes attrs) {

        if (attrs.isRegularFile()) {

          Path path2 = pubDir.relativize(path);

          Path path3 = Path.of("/").resolve(path2);

          try {

            ChannelHandler channelHandler = newHandlerInstance(path);

            routerTable.put(path3, channelHandler);

            logger.debug("Loaded the handler {} {}", path3, channelHandler);

          } catch (Exception e) {

            logger.warn("Failed to load the handler {}", path3, e);

          }

        }

        return FileVisitResult.CONTINUE;

      }

      @Override
      public FileVisitResult visitFileFailed(Path path, IOException e) {

        logger.warn("Failed to visit the file {}", path, e);

        return FileVisitResult.CONTINUE;

      }

    };

    try {

      Files.walkFileTree(pubDir, fileVisitor);

    } catch (Exception e) {

      logger.warn("Failed to walk the tree", e);

    }

  }

  public ChannelHandler newHandlerInstance(Path path) throws Exception {

    ChannelHandler channelHandler;

    if (path.toString().endsWith(".jar")) {

      URL[] urls = { path.toUri().toURL() };

      ClassLoader loader = URLClassLoader.newInstance(urls);

      Class<?> clazz = loader.loadClass("MyChannelHandler");

      channelHandler = (ChannelHandler) clazz.getConstructor().newInstance();

    } else {

      channelHandler = new MyFileHandler(path);

    }

    return channelHandler;

  }

  public ChannelHandler route(String path) {

    ChannelHandler channelHandler = null;

    if (!path.endsWith(".jar")) {

      Path path2 = Path.of(path);

      Path path3 = path2.normalize();

      boolean isFound = false;

      if (path.endsWith("/")) {

        isFound = 
          (channelHandler = routerTable.get(path3.resolve("index.html"))) != null ||
          (channelHandler = routerTable.get(path3.resolve("index.jar"))) != null
        ;

      } else {

        isFound =
          (channelHandler = routerTable.get(path3)) != null ||
          (channelHandler = routerTable.get(Path.of(path3.toString().replaceFirst("\\.[^\\.]+$", "") + ".jar"))) != null ||
          (channelHandler = routerTable.get(path3.resolve("index.html"))) != null ||
          (channelHandler = routerTable.get(path3.resolve("index.jar"))) != null ||
          (channelHandler = routerTable.get(path3.resolveSibling("default.jar"))) != null
        ;

      }

    }

    logger.debug("Hitted the handler {} {}", path, channelHandler);

    return channelHandler;

  }

}

