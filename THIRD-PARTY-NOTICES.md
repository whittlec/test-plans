# Third-Party Notices

Test Plans is licensed under the Apache License 2.0. See `LICENSE`.

The built CLI JAR is a shaded JAR. It contains the runtime dependencies listed
below. Other modules use the same core dependencies. Test-only dependencies
are not included in the CLI JAR.

Copies of the license texts are in the `licenses/` directory of the repository.
Built JARs include `META-INF/LICENSE`, `META-INF/THIRD-PARTY-NOTICES.md` and
the files from `licenses/` under `META-INF/licenses/`.

## Runtime dependencies

### Apache License 2.0

- `org.asciidoctor:asciidoctorj:2.5.13`
- `org.asciidoctor:asciidoctorj-api:2.5.13`
- `com.beust:jcommander:1.82`
- `com.github.jnr:jffi:1.3.13` (including the `native` classifier; also offered under LGPL 3.0, this project uses Apache 2.0)
- `com.github.jnr:jnr-a64asm:1.0.0`
- `com.github.jnr:jnr-constants:0.10.4`
- `com.github.jnr:jnr-enxio:0.32.17`
- `com.github.jnr:jnr-ffi:2.2.16`
- `com.github.jnr:jnr-netdb:1.2.0`
- `com.github.jnr:jnr-unixsocket:0.38.22`
- `com.headius:backport9:1.13`
- `com.headius:invokebinder:1.13`
- `com.headius:options:1.6`
- `commons-logging:commons-logging:1.2`
- `de.rototor.pdfbox:graphics2d:0.32`
- `joda-time:joda-time:2.12.7`
- `me.qmx.jitescript:jitescript:0.4.1`
- `org.apache.pdfbox:fontbox:2.0.24`
- `org.apache.pdfbox:pdfbox:2.0.24`
- `org.apache.pdfbox:xmpbox:2.0.24`

License text: `LICENSE` (Apache License 2.0).

### MIT License

- `com.github.jnr:jnr-x86asm:1.0.2`
- `io.cucumber:gherkin:26.2.0` (Copyright (c) Cucumber Ltd, Gaspar Nagy, Björn Rasmusson, Peter Sergeant)
- `io.cucumber:messages:22.0.0` (Cucumber contributors)
- `io.cucumber:tag-expressions:6.0.0` (Cucumber contributors)
- `org.jruby.jcodings:jcodings:1.0.58`
- `org.jruby.joni:joni:2.2.1`
- `org.jsoup:jsoup:1.18.3` (Copyright (c) Jonathan Hedley)

License text: `licenses/MIT.txt`.

### BSD Licenses

- BSD 2-Clause:
  - `org.commonmark:commonmark:0.21.0`
  - `org.commonmark:commonmark-ext-gfm-tables:0.21.0`
  - License text: `licenses/BSD-2-Clause.txt`.
- BSD 3-Clause:
  - `org.ow2.asm:asm:9.2`
  - `org.ow2.asm:asm-analysis:9.2`
  - `org.ow2.asm:asm-commons:9.2`
  - `org.ow2.asm:asm-tree:9.2`
  - `org.ow2.asm:asm-util:9.2`
  - License text: `licenses/BSD-3-Clause.txt`.
- BSD-style:
  - `org.jruby:jzlib:1.1.5`
  - See the license notices in the JZlib distribution.

### GNU Lesser General Public License, version 2.1 or later

- `com.openhtmltopdf:openhtmltopdf-core:1.0.10`
- `com.openhtmltopdf:openhtmltopdf-pdfbox:1.0.10`

These libraries are used without changes. Their copyright and license notice is
in `licenses/OpenHTMLtoPDF-LICENSE.txt`. The license text for LGPL 2.1 is in
`licenses/LGPL-2.1.txt`, and the GPL 2.0 text it refers to is in
`licenses/GPL-2.0.txt`.

The complete source code for these exact versions is available from Maven
Central:

- https://repo.maven.apache.org/maven2/com/openhtmltopdf/openhtmltopdf-core/1.0.10/openhtmltopdf-core-1.0.10-sources.jar
- https://repo.maven.apache.org/maven2/com/openhtmltopdf/openhtmltopdf-pdfbox/1.0.10/openhtmltopdf-pdfbox-1.0.10-sources.jar

This project offers the source code by written request for at least three years
from the date of distribution. To request it, open an issue at
https://github.com/whittlec/test-plans/issues. We will provide the source for no
more than the cost of distribution.

### Eclipse Public License 2.0 (chosen from tri-licensed components)

- `org.jruby:jruby:9.4.7.0` (also offered under GPL 2.0 or LGPL 2.1)
- `org.jruby:jruby-base:9.4.7.0` (also offered under GPL 2.0 or LGPL 2.1)
- `org.jruby:jruby-stdlib:9.4.7.0` (also offered under GPL 2.0 or LGPL 2.1)
- `com.github.jnr:jnr-posix:3.1.19` (also offered under GPL 2.0 or LGPL 2.1)

This project uses the EPL 2.0 terms for these components. The EPL 2.0 text is in
`licenses/EPL-2.0.txt`. The JRuby copyright and third-party notices are in
`licenses/JRuby-COPYING.txt` and `licenses/JRuby-LICENSE.RUBY.txt`.

The source code for these exact versions is available from Maven Central:

- https://repo.maven.apache.org/maven2/org/jruby/jruby/9.4.7.0/jruby-9.4.7.0-sources.jar
- https://repo.maven.apache.org/maven2/org/jruby/jruby-base/9.4.7.0/jruby-base-9.4.7.0-sources.jar
- https://repo.maven.apache.org/maven2/org/jruby/jruby-stdlib/9.4.7.0/jruby-stdlib-9.4.7.0-sources.jar
- https://repo.maven.apache.org/maven2/com/github/jnr/jnr-posix/3.1.19/jnr-posix-3.1.19-sources.jar

### Eclipse Public License 1.0

- `org.jruby:dirgra:0.3`

The EPL 1.0 text is in `licenses/EPL-1.0.txt`. The source code is available at
https://repo.maven.apache.org/maven2/org/jruby/dirgra/0.3/dirgra-0.3-sources.jar.

## Source code and attribution

The source code of this project is at https://github.com/whittlec/test-plans.
The source code and copyright notices of each dependency are available from its
project site or its source JAR on Maven Central.
