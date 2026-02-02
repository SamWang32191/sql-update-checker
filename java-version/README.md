# sql-checker

> sql-checker

This project uses Kapok, the Java framework tailored for SoftLeader standards.

If you want to learn more about Kapok, please visit [https://kapok.cloud.softleader.com.tw](https://kapok.cloud.softleader.com.tw).

## Getting Started

Frequently used commands for development or maintenance are documented in the `Makefile`,
it's recommended to review the associated documentation available at [this link](https://kapok.cloud.softleader.com.tw/docs/guides/makefile/) for more details.

### Running the Application

To run the application, use the following command:

```shell
make run
```

### Packaging the Container Image

You can build the optimized container image with:

```shell
make build
```

Or build the image directly to a Docker daemon with:

```shell
make build-docker
```

Alternatively, you can build and save the image to disk as a tarball with:

```shell
make build-tar
```

For more comprehensive instructions, please refer to [this link](https://kapok.cloud.softleader.com.tw/docs/guides/conatiner-image/).

### Deploying to Kubernetes

To deploy to Kubernetes cluster specified in `~/.kube/config`, use the following command:

```shell
make deploy
```
## Documentation

### References

For further reference, please consider the following sections:

* [Kapok](https://kapok.cloud.softleader.com.tw)
* [Kapok GitHub](https://github.com/softleader/kapok)
* [Spotless](https://github.com/diffplug/spotless)
* [SoftLeader Kubernetes Engine (SLKE)](https://slke.cloud.softleader.com.tw)

### Guides

The following guides illustrate how to use some features concretely:

* [Getting Started](https://kapok.cloud.softleader.com.tw/docs/get-started/)
* [Kapok Modules](https://kapok.cloud.softleader.com.tw/docs/modules/)
* [Kapok Guides](https://kapok.cloud.softleader.com.tw/docs/guides/)

