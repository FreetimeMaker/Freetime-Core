"""Guard against re-enabling remote publishing."""

import re
import unittest
from pathlib import Path


class PublishingEndpointTests(unittest.TestCase):
    def test_publishing_repositories_are_local(self):
        root = Path(__file__).resolve().parents[2]
        build = (root / "build.gradle.kts").read_text()
        urls = re.findall(r"(?m)^[ \t]*url[ \t]*=([^}]*)", build)
        self.assertEqual(
            [re.sub(r"\s+", "", url) for url in urls],
            [
                'rootProject.layout.buildDirectory.dir("native-maven").get().asFile.toURI()',
                'rootProject.layout.buildDirectory.dir("public-maven").get().asFile.toURI()',
            ],
        )


if __name__ == "__main__":
    unittest.main()
