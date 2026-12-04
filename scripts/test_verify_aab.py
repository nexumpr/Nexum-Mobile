import unittest
from verify_aab import fingerprint, FingerprintError

A = ":".join(["AB"] * 32)
B = ":".join(["CD"] * 32)


class FingerprintTest(unittest.TestCase):
    def test_formato_printcert(self):
        self.assertEqual(fingerprint(f"Certificate fingerprints:\n\t SHA1: 00:11\n\t SHA256: {A}\n"), "AB" * 32)

    def test_formato_list(self):
        self.assertEqual(fingerprint(f"Certificate fingerprint (SHA-256): {A.lower()}\n"), "AB" * 32)

    def test_ambos_formatos_coinciden(self):
        self.assertEqual(fingerprint(f"SHA256: {A}"), fingerprint(f"(SHA-256): {A}"))

    def test_diferentes(self):
        self.assertNotEqual(fingerprint(f"SHA256: {A}"), fingerprint(f"SHA256: {B}"))

    def test_ausente(self):
        for t in ("", None, "SHA1: 00:11:22"):
            with self.assertRaises(FingerprintError):
                fingerprint(t)

    def test_invalida_longitud(self):
        with self.assertRaises(FingerprintError):
            fingerprint("SHA256: AB:CD")

    def test_ambigua(self):
        with self.assertRaises(FingerprintError):
            fingerprint(f"SHA256: {A}\nSHA256: {B}")

    def test_repetida_identica_no_es_ambigua(self):
        self.assertEqual(fingerprint(f"SHA256: {A}\nSHA256: {A}"), "AB" * 32)


if __name__ == "__main__":
    unittest.main()
