import { Card, PageHeader } from '../components/Card';

export function ComingSoon({ title }: { title: string }) {
  return (
    <>
      <PageHeader title={title} />
      <Card>
        <p className="text-sm text-muted">This screen is built in an upcoming slice.</p>
      </Card>
    </>
  );
}
