"""Host-only regression tests: no adb process or device is used."""
import runpy
import unittest
from pathlib import Path

isolate = runpy.run_path(str(Path(__file__).with_name('run-instrumented.py')))['isolate_emulator']


class IsolationTest(unittest.TestCase):
    def exercise(self, changed=None):
        calls = []
        answers = {'ro.kernel.qemu': '1', 'sys.boot_completed': '1', 'airplane_mode_on': '1'}
        answers.update(changed or {})

        def fake(*args):
            calls.append(args)
            return answers.get(args[-1], '')

        if changed:
            with self.assertRaises(ValueError):
                isolate(fake)
        else:
            isolate(fake)
        return calls

    def test_physical_or_occupied_device_untouched(self):
        for changed in ({'ro.kernel.qemu': ''}, {'sys.boot_completed': ''}, {'com.pactogg.app': 'package:com.pactogg.app'}):
            self.assertFalse(any('enable' in cmd for cmd in self.exercise(changed)))

    def test_fail_closed_on_remaining_network(self):
        self.exercise({'global': '2: wlan0 inet 10.0.0.2/24'})
        self.exercise({'airplane_mode_on': '0'})

    def test_clean_emulator_radios_disabled_before_address_check(self):
        calls = self.exercise()
        self.assertIn(('shell', 'svc', 'wifi', 'disable'), calls[:-1])
        self.assertIn(('shell', 'svc', 'data', 'disable'), calls[:-1])
        self.assertEqual('global', calls[-1][-1])


if __name__ == '__main__':
    unittest.main(verbosity=2)
