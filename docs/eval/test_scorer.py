"""Regression tests for the scorer, so the hyphen defect has a test and not only a fix.

The defect: the reader decodes "nested sub-folders" as "nested sub - folders", because the tokenizer splits
the hyphen, and the committed flat() left that spacing, so containment failed on the item where the span was
literally the answer. One item of 39 moved on both metrics when it was fixed.

The guard that matters as much as the fix: normalisation must not collapse a hyphen that carries meaning.
"well-known" and "wellknown" are different words, and a scorer that treats them as one buys the hyphen item
at the price of real false positives.

Run: python3 docs/eval/test_scorer.py
"""
import unittest

import rescore as R


def contains(hay, needle, fixed):
    return R.contains(hay, needle, fixed)


class TestHyphenSpacing(unittest.TestCase):
    def test_spaced_hyphen_matches_under_fixed(self):
        self.assertTrue(contains("I do not use nested sub-folders.", "nested sub - folders", True))

    def test_spaced_hyphen_fails_under_paper(self):
        self.assertFalse(contains("I do not use nested sub-folders.", "nested sub - folders", False))

    def test_the_committed_item(self):
        span = "i do not use nested sub - folders"
        gold = "I do not use nested sub-folders"
        self.assertTrue(contains(span, gold, True))
        self.assertFalse(contains(span, gold, False))

    def test_a_hyphen_with_meaning_is_not_collapsed(self):
        self.assertFalse(contains("this is a well-known problem", "wellknown problem", True))
        self.assertFalse(contains("the subfolders are flat", "sub - folders", True))


class TestOtherNormalisation(unittest.TestCase):
    def test_curly_quotes(self):
        self.assertTrue(contains("Rust will never create \u201cdeep\u201d copies", 'create "deep" copies', True))

    def test_em_dash_and_en_dash(self):
        self.assertTrue(contains("the answer \u2014 as stated \u2014 is three", "answer - as stated - is three", True))

    def test_space_before_punctuation(self):
        self.assertTrue(contains("the value will be dropped .", "the value will be dropped.", True))

    def test_exact_span_normalisation(self):
        self.assertEqual(R.norm_span("  Nested sub - folders. ", True), "nested sub-folders")
        self.assertEqual(R.norm_span("- the value will be dropped", True), "the value will be dropped")

    def test_containment_is_not_symmetric(self):
        self.assertTrue(contains("a longer sentence about the heap", "the heap", True))
        self.assertFalse(contains("the heap", "a longer sentence about the heap", True))


class TestScorerModesAreDistinct(unittest.TestCase):
    def test_fixed_is_strictly_more_permissive(self):
        cases = [("sub - folders", "sub-folders"), ("a \u2014 b", "a - b")]
        for hay, needle in cases:
            self.assertFalse(contains(hay, needle, False))
            self.assertTrue(contains(hay, needle, True))


if __name__ == "__main__":
    unittest.main(verbosity=2)
